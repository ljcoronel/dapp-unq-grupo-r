package com.dappunq.service;

import com.dappunq.model.order.Orden;
import com.dappunq.model.order.TipoOperacionOrden;
import com.dappunq.model.valuation.*;
import com.dappunq.persistence.entities.HoldingEntity;
import com.dappunq.persistence.HoldingRepository;
import com.dappunq.persistence.entities.MetricNormalizationEntity;
import com.dappunq.persistence.NormalizationRangeRepository;
import com.dappunq.persistence.PlayerRepository;
import com.dappunq.persistence.entities.StrategyConfigEntity;
import com.dappunq.persistence.entities.ValuationEntity;
import com.dappunq.persistence.ValuationRepository;
import com.dappunq.persistence.ValuationPersistenceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HoldingsValuationService {

    private static final Logger log = LoggerFactory.getLogger(HoldingsValuationService.class);

    private final HoldingRepository holdings;
    private final ValuationRepository valuationRepository;
    private final PlayerRepository players;
    private final ValuationPersistenceMapper mapper;
    private final NormalizationRangeRepository normalizationRangeRepository;
    private final PlayerValuationCalculator calculator = new PlayerValuationCalculator();

    public HoldingsValuationService(HoldingRepository holdings,
                                    ValuationRepository valuationRepository,
                                    PlayerRepository players,
                                    ValuationPersistenceMapper mapper,
                                    NormalizationRangeRepository normalizationRangeRepository) {
        this.holdings = holdings;
        this.valuationRepository = valuationRepository;
        this.players = players;
        this.mapper = mapper;
        this.normalizationRangeRepository = normalizationRangeRepository;
    }

    @Transactional
    public int revalue(Long userId, StrategyConfigEntity ce, ExecutionType type) {
        NormalizationContext context = currentNormalizationContext();
        if (context.isEmpty()) {
            List<PlayerSnapshot> snapshots = players.findAll().stream().map(mapper::toSnapshot).toList();
            context = calculator.buildNormalizationContext(snapshots);
            normalizationRangeRepository.replaceCurrentRanges(context.ranges().values().stream()
                    .map(range -> new MetricNormalizationEntity(
                            range.metric(), range.minimum(), range.maximum(), java.time.Instant.now()))
                    .toList());
        }
        StrategyConfig c = new StrategyConfig(ce.getTipoEstrategia(), mapper.read(ce.getPesos()));
        int n = 0;

        for (HoldingEntity h : holdings.findByUserId(userId)) {
            PlayerSnapshot playerSnapshot = mapper.toSnapshot(h.getPlayer());
            BigDecimal v = calculator.calculate(playerSnapshot, c, context, h.getValorUnitario());
            h.valuate(v);
            holdings.save(h);
            valuationRepository.save(new ValuationEntity(h.getUser(), h.getPlayer(), v, c.tipo(), type));
            n++;
        }
        log.info("Revaluadas {} tenencias para el usuario {} con tipo {}", n, userId, type);
        return n;
    }

    @Transactional
    public List<Holding> list(Long id) {
        return holdings.findByUserId(id).stream()
                .map(mapper::toModel)
                .toList();
    }

    @Transactional
    public BigDecimal valorActual(Long usuarioId) {
        return holdings.valorActual(usuarioId);
    }

    public Map<Long, BigDecimal> gananciasPerdidasPorJugador(Long usuarioId, List<Holding> tenencias,
                                                               List<Orden> ordenesEjecutadas) {
        Map<Long, ResultadoPosicion> resultados = calcularPosiciones(usuarioId, ordenesEjecutadas);
        Map<Long, Holding> tenenciasPorJugador = tenencias.stream()
                .collect(Collectors.toMap(Holding::getJugadorId, holding -> holding));

        for (Map.Entry<Long, ResultadoPosicion> entry : resultados.entrySet()) {
            Holding holding = tenenciasPorJugador.get(entry.getKey());
            int tokensEnTenencia = holding == null ? 0 : holding.getTokens();
            validarCantidadTenencia(entry.getKey(), entry.getValue().tokens, tokensEnTenencia);
        }

        Map<Long, BigDecimal> gananciasPerdidas = new HashMap<>();
        for (Holding holding : tenencias) {
            if (holding.getTokens() <= 0) {
                continue;
            }
            ResultadoPosicion resultado = resultados.getOrDefault(
                    holding.getJugadorId(), new ResultadoPosicion());
            validarCantidadTenencia(holding.getJugadorId(), resultado.tokens, holding.getTokens());
            gananciasPerdidas.put(holding.getJugadorId(), resultado.total(holding.getValorTotal()));
        }
        return gananciasPerdidas;
    }

    private Map<Long, ResultadoPosicion> calcularPosiciones(Long usuarioId, List<Orden> ordenes) {
        Map<Long, ResultadoPosicion> resultados = new HashMap<>();
        List<Orden> operacionesLiquidadas = ordenes.stream()
                .filter(orden -> orden.getPrecioLiquidado() != null)
                .toList();
        operacionesLiquidadas.forEach(orden -> {
            if (orden.getFechaEjecucion() == null) {
                throw new IllegalStateException("La orden liquidada " + orden.getId()
                        + " no tiene fecha de ejecución");
            }
        });
        operacionesLiquidadas.stream()
                .sorted(Comparator.comparing(Orden::getFechaEjecucion)
                        .thenComparing(Orden::getFechaEmision))
                .forEach(orden -> {
                    boolean compraDelUsuario = orden.getTipoOperacion() == TipoOperacionOrden.COMPRA
                            && usuarioId.equals(orden.getCompradorId());
                    boolean ventaDelUsuario = orden.getTipoOperacion() == TipoOperacionOrden.VENTA
                            && usuarioId.equals(orden.getVendedorId());
                    if (compraDelUsuario || ventaDelUsuario) {
                        resultados.computeIfAbsent(orden.getJugadorId(), ignored -> new ResultadoPosicion())
                                .aplicar(orden, compraDelUsuario);
                    }
                });
        return resultados;
    }

    private void validarCantidadTenencia(Long jugadorId, long tokensReconstruidos, int tokensEnTenencia) {
        if (tokensReconstruidos != tokensEnTenencia) {
            throw new IllegalStateException("La cantidad reconstruida de tokens para el jugador "
                    + jugadorId + " (" + tokensReconstruidos
                    + ") no coincide con la tenencia actual (" + tokensEnTenencia + ")");
        }
    }

    private static final class ResultadoPosicion {
        private long tokens;
        private BigDecimal costoRestante = BigDecimal.ZERO;
        private BigDecimal gananciaRealizada = BigDecimal.ZERO;

        private void aplicar(Orden orden, boolean compra) {
            int cantidad = orden.getCantidad();
            BigDecimal importe = orden.getPrecioLiquidado();
            if (cantidad <= 0 || importe.signum() < 0) {
                throw new IllegalStateException("La orden liquidada " + orden.getId()
                        + " tiene cantidad o importe inválido");
            }

            if (compra) {
                tokens = Math.addExact(tokens, cantidad);
                costoRestante = costoRestante.add(importe);
                return;
            }

            if (cantidad > tokens) {
                throw new IllegalStateException("La venta liquidada " + orden.getId()
                        + " supera la cantidad reconstruida de tokens del jugador "
                        + orden.getJugadorId());
            }

            BigDecimal costoVendido = cantidad == tokens
                    ? costoRestante
                    : costoRestante.multiply(BigDecimal.valueOf(cantidad))
                            .divide(BigDecimal.valueOf(tokens), MathContext.DECIMAL128);
            gananciaRealizada = gananciaRealizada.add(importe.subtract(costoVendido));
            costoRestante = costoRestante.subtract(costoVendido);
            tokens -= cantidad;
        }

        private BigDecimal total(BigDecimal valorActual) {
            return gananciaRealizada.add(valorActual).subtract(costoRestante)
                    .setScale(2, RoundingMode.HALF_UP);
        }
    }

    private NormalizationContext currentNormalizationContext() {
        EnumMap<Metric, NormalizationRange> ranges = new EnumMap<>(Metric.class);
        normalizationRangeRepository.findCurrentRanges().forEach(entity ->
            ranges.put(entity.getMetric(), mapper.toNormalizationRange(entity)));
        return new NormalizationContext(ranges);
    }
}
