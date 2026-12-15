package com.dappunq.controller;

import com.dappunq.controller.mapper.ValuationDtoMapper;
import com.dappunq.dto.order.OrdenResponse;
import com.dappunq.dto.portfolio.HoldingPortfolioResponse;
import com.dappunq.dto.portfolio.PortfolioResponse;
import com.dappunq.dto.valuation.HoldingResponse;
import com.dappunq.model.order.Orden;
import com.dappunq.model.valuation.Holding;
import com.dappunq.service.HoldingsValuationService;
import com.dappunq.service.order.ConsultarOrdenesService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users/{usuarioId}")
public class HoldingControllerRest {

    private final HoldingsValuationService holdings;
    private final ValuationDtoMapper mapper;
    private final ConsultarOrdenesService orderService;

    public HoldingControllerRest(HoldingsValuationService holdings, ValuationDtoMapper mapper,
                                 ConsultarOrdenesService orderService) {
        this.holdings = holdings;
        this.mapper = mapper;
        this.orderService = orderService;
    }

    @GetMapping("/holdings")
    public List<HoldingResponse> holdings(@PathVariable Long usuarioId) {
        return holdings.list(usuarioId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @GetMapping("/portfolio")
    public PortfolioResponse getPortfolio(@PathVariable Long usuarioId) {
        Map<Long, Double> preciosPromedio = orderService.precioPromedioCompraPorJugador(usuarioId);
        List<Holding> tenencias = holdings.list(usuarioId);
        List<Orden> ordenesEjecutadas = orderService.ejecutadas(usuarioId);
        Map<Long, BigDecimal> gananciasPerdidas =
                holdings.gananciasPerdidasPorJugador(usuarioId, tenencias, ordenesEjecutadas);

        List<HoldingPortfolioResponse> holdingsList = tenencias.stream()
                .filter(holding -> holding.getTokens() > 0)
                .map(holding -> {
                    HoldingResponse holdingResponse = mapper.toResponse(holding);
                    return new HoldingPortfolioResponse(
                            holdingResponse,
                            preciosPromedio.get(holdingResponse.jugadorId()),
                            gananciasPerdidas.get(holdingResponse.jugadorId()));
                })
                .toList();
        BigDecimal valorActual = holdings.valorActual(usuarioId);
        List<OrdenResponse> ordenes = ordenesEjecutadas.stream()
                .map(OrdenResponse::from)
                .toList();
        return new PortfolioResponse(holdingsList, valorActual, ordenes);
    }
}
