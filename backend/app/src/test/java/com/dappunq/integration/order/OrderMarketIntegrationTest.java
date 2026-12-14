package com.dappunq.integration.order;

import com.dappunq.adapter.InvitationMailSender;
import com.dappunq.model.valuation.Metric;
import com.dappunq.dto.order.CrearOrdenRequest;
import com.dappunq.model.order.EstadoOrden;
import com.dappunq.model.order.Orden;
import com.dappunq.model.order.exception.OrdenException;
import com.dappunq.model.order.TipoOperacionOrden;
import com.dappunq.model.valuation.StrategyStatus;
import com.dappunq.model.valuation.StrategyType;
import com.dappunq.persistence.ApiKeyRepository;
import com.dappunq.persistence.entities.HoldingEntity;
import com.dappunq.persistence.HoldingRepository;
import com.dappunq.persistence.JpaUserEntityRepository;
import com.dappunq.persistence.entities.LeagueEntity;
import com.dappunq.persistence.LeagueRepository;
import com.dappunq.persistence.entities.PlayerEntity;
import com.dappunq.persistence.PlayerRepository;
import com.dappunq.persistence.entities.StrategyConfigEntity;
import com.dappunq.persistence.StrategyConfigRepository;
import com.dappunq.persistence.entities.TeamEntity;
import com.dappunq.persistence.TeamRepository;
import com.dappunq.persistence.entities.UserEntity;
import com.dappunq.persistence.ValuationRepository;
import com.dappunq.persistence.ValuationPersistenceMapper;
import com.dappunq.persistence.invitacion.JpaInvitacionEntityRepository;
import com.dappunq.persistence.order.JpaOrdenEntityRepository;
import com.dappunq.persistence.order.OrdenEntity;
import com.dappunq.service.AuthService;
import com.dappunq.service.InvitacionService;
import com.dappunq.service.ScrapingService;
import com.dappunq.service.order.CancelarOrdenService;
import com.dappunq.service.order.ConsultarOrdenesService;
import com.dappunq.service.order.CrearOrdenCompraService;
import com.dappunq.service.order.CrearOrdenVentaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.dappunq.config.TestcontainersConfig.POSTGRES_IMAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class OrderMarketIntegrationTest {
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(POSTGRES_IMAGE);

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        postgres.start();
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @MockitoBean
    private ScrapingService scrapingService;
    @MockitoBean
    private InvitationMailSender mailSender;

    @Autowired private CrearOrdenCompraService buys;
    @Autowired private CrearOrdenVentaService sells;
    @Autowired private CancelarOrdenService cancellations;
    @Autowired private ConsultarOrdenesService queries;
    @Autowired private JpaUserEntityRepository users;
    @Autowired private StrategyConfigRepository strategies;
    @Autowired private PlayerRepository players;
    @Autowired private TeamRepository teams;
    @Autowired private LeagueRepository leagues;
    @Autowired private HoldingRepository holdings;
    @Autowired private JpaOrdenEntityRepository orders;
    @Autowired private ValuationRepository valuationHistory;
    @Autowired private ApiKeyRepository apiKeys;
    @Autowired private ValuationPersistenceMapper valuationMapper;

    @Autowired private InvitacionService invitacionService;
    @Autowired private AuthService authService;
    @Autowired private JpaInvitacionEntityRepository invitationRepository;

    private UserEntity buyer;
    private UserEntity seller;
    private PlayerEntity player;

    @BeforeEach
    void setUp() {
        clean();
        buyer = userWithStrategy("buyer");
        seller = userWithStrategy("seller");
        player = createPlayer();
        holdings.save(new HoldingEntity(seller, player, 10, new BigDecimal("5.00")));
    }

    @AfterEach
    void cleanUp() {
        clean();
    }

    @Test
    void compraYVentaReservanLiquidarCreditosTokensYValuanTenenciaNueva() {
        var pendingBuy = crearCompra(request(buyer, 3, "20.00", "2.00"));
        assertEquals(EstadoOrden.PENDIENTE, pendingBuy.getEstado());
        assertEquals(0, user(buyer.getId()).getCreditosDisponibles().compareTo(new BigDecimal("38.00")));
        assertEquals(0, user(buyer.getId()).getCreditosBloqueados().compareTo(new BigDecimal("62.00")));

        var executedSell = crearVenta(request(seller, 3, "20.00", "0.00"));
        assertEquals(EstadoOrden.EJECUTADA, executedSell.getEstado());
        assertEquals(0, executedSell.getPrecioLiquidado().compareTo(new BigDecimal("60.00")));
        assertEquals(40, user(buyer.getId()).getCreditosDisponibles().intValueExact());
        assertEquals(BigDecimal.ZERO.setScale(2), user(buyer.getId()).getCreditosBloqueados());
        assertEquals(0, user(seller.getId()).getCreditosDisponibles().compareTo(new BigDecimal("160.00")));

        HoldingEntity buyerHolding = holdings.findByUserIdAndPlayerId(buyer.getId(), player.getId()).orElseThrow();
        HoldingEntity sellerHolding = holdings.findByUserIdAndPlayerId(seller.getId(), player.getId()).orElseThrow();
        assertEquals(3, buyerHolding.getTokens());
        assertNotEquals(new BigDecimal("21.00"), buyerHolding.getValorUnitario());
        assertEquals(7, sellerHolding.getTokens());
        assertEquals(0, sellerHolding.getTokensBloqueados());
    }

    @Test
    void agregadosHistoricosIncluyenSoloComprasEjecutadas() {
        crearCompra(request(buyer, 1, "20.00", "2.00"));
        crearVenta(request(seller, 1, "21.00", "0.00"));
        crearCompra(request(buyer, 2, "1.00", "0.00"));

        assertEquals(1L, orders.countExecutedPurchases());
        assertEquals(1L, orders.sumExecutedPurchaseQuantity());
        assertEquals(0, orders.sumExecutedPurchaseVolume().compareTo(new BigDecimal("21.00")));
    }

    @Test
    void rechazaOrdenSinEstrategiaSinReservarCreditos() {
        UserEntity userWithoutStrategy = users.save(new UserEntity("no_strategy", "no-strategy@example.com", "password"));
        var orderRequest = request(userWithoutStrategy, 1, "10.00", "0.00");

        assertThrows(OrdenException.class,
                () -> crearCompra(orderRequest));
        UserEntity reloaded = user(userWithoutStrategy.getId());
        assertEquals(0, reloaded.getCreditosDisponibles().compareTo(new BigDecimal("100.00")));
        assertEquals(BigDecimal.ZERO.setScale(2), reloaded.getCreditosBloqueados());
    }

    @Test
    void rechazaCompraSinFondosConPrecisionInvalidaOCantidadExcesivaSinReservasParciales() {
        buyer.setCreditosDisponibles(new BigDecimal("20.99"));
        users.save(buyer);

        var sinFondosRequest = request(buyer, 1, "20.00", "1.00");
        var precisionInvalidaRequest = request(buyer, 1, "1.001", "0.00");
        var cantidadExcesivaRequest = request(buyer, 101, "1.00", "0.00");

        assertThrows(OrdenException.class, () -> crearCompra(sinFondosRequest));
        assertThrows(OrdenException.class, () -> crearCompra(precisionInvalidaRequest));
        assertThrows(OrdenException.class, () -> crearCompra(cantidadExcesivaRequest));

        UserEntity reloaded = user(buyer.getId());
        assertEquals(0, reloaded.getCreditosDisponibles().compareTo(new BigDecimal("20.99")));
        assertEquals(BigDecimal.ZERO.setScale(2), reloaded.getCreditosBloqueados());
        assertTrue(orders.findAll().isEmpty());
    }

    @Test
    void ventaRechazaTokensInsuficientesYExigeEstrategiaSinBloqueoParcial() {
        var tokensInsuficientesRequest = request(seller, 11, "10.00", "0.00");
        assertThrows(OrdenException.class, () -> crearVenta(tokensInsuficientesRequest));
        assertEquals(0, holdings.findByUserIdAndPlayerId(seller.getId(), player.getId())
                .orElseThrow().getTokensBloqueados());

        crearVenta(request(seller, 7, "10.00", "0.00"));
        var tokensRestantesInsuficientesRequest = request(seller, 4, "10.00", "0.00");
        var cantidadCeroRequest = request(seller, 0, "10.00", "0.00");
        var precisionInvalidaRequest = request(seller, 1, "1.001", "0.00");

        assertThrows(OrdenException.class, () -> crearVenta(tokensRestantesInsuficientesRequest));
        assertThrows(OrdenException.class, () -> crearVenta(cantidadCeroRequest));
        assertThrows(OrdenException.class, () -> crearVenta(precisionInvalidaRequest));
        assertEquals(7, holdings.findByUserIdAndPlayerId(seller.getId(), player.getId())
                .orElseThrow().getTokensBloqueados());

        UserEntity withoutStrategy = users.save(new UserEntity("seller_without_strategy", "seller-no-strategy@example.com", "password"));
        holdings.save(new HoldingEntity(withoutStrategy, player, 5));
        var sinEstrategiaRequest = request(withoutStrategy, 1, "10.00", "0.00");
        assertThrows(OrdenException.class, () -> crearVenta(sinEstrategiaRequest));
        assertEquals(0, holdings.findByUserIdAndPlayerId(withoutStrategy.getId(), player.getId())
                .orElseThrow().getTokensBloqueados());
    }

    @Test
    void soloUnaCompraConcurrenteConsumeLaVentaCompleta() throws Exception {
        UserEntity buyerTwo = userWithStrategy("buyer_two");
        crearVenta(request(seller, 2, "10.00", "0.00"));
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<?> first = executor.submit(() -> {
                await(start);
                return crearCompra(request(buyer, 2, "10.00", "0.00"));
            });
            Future<?> second = executor.submit(() -> {
                await(start);
                return crearCompra(request(buyerTwo, 2, "10.00", "0.00"));
            });
            start.countDown();
            first.get();
            second.get();
        } finally {
            executor.shutdownNow();
        }

        List<OrdenEntity> saved = orders.findAll();
        assertEquals(1, saved.stream().filter(order -> order.getEstado() == EstadoOrden.EJECUTADA
                && order.getTipoOperacion() == TipoOperacionOrden.VENTA).count());
        assertEquals(1, saved.stream().filter(order -> order.getEstado() == EstadoOrden.EJECUTADA
                && order.getTipoOperacion() == TipoOperacionOrden.COMPRA).count());
        assertEquals(1, saved.stream().filter(order -> order.getEstado() == EstadoOrden.PENDIENTE
                && order.getTipoOperacion() == TipoOperacionOrden.COMPRA).count());
        assertEquals(8, holdings.findByUserIdAndPlayerId(seller.getId(), player.getId())
                .orElseThrow().getTokens());
    }

    @Test
    void superuserLiquidezTienePrioridadSiHayTokensLibres() {
        UserEntity superuser = userWithStrategy("superuser");
        holdings.save(new HoldingEntity(superuser, player, 5));

        var executedBuy = crearCompra(request(buyer, 2, "15.00", "1.00"));

        assertEquals(EstadoOrden.EJECUTADA, executedBuy.getEstado());
        assertEquals(2, orders.findAll().size());
        assertEquals(3, holdings.findByUserIdAndPlayerId(superuser.getId(), player.getId())
                .orElseThrow().getTokens());
    }

    @Test
    void superuserSinInventarioSuficienteNoCreaVentaYNoSeAutoCoincide() {
        UserEntity superuser = userWithStrategy("superuser");
        holdings.save(new HoldingEntity(superuser, player, 1));

        var pendingBuy = crearCompra(request(buyer, 2, "15.00", "1.00"));
        assertEquals(EstadoOrden.PENDIENTE, pendingBuy.getEstado());
        assertEquals(1, orders.findAll().size());

        var pendingSale = crearVenta(request(superuser, 1, "15.00", "0.00"));
        assertEquals(EstadoOrden.PENDIENTE, pendingSale.getEstado());
        var superuserBuy = crearCompra(request(superuser, 1, "15.00", "0.00"));
        assertEquals(EstadoOrden.PENDIENTE, superuserBuy.getEstado());
        assertEquals(EstadoOrden.PENDIENTE, orders.findById(pendingSale.getId()).orElseThrow().getEstado());
    }

    @Test
    void consultasFiltranPorPropietarioYCancelarLiberaLaReservaCompleta() {
        var pendingBuy = crearCompra(request(buyer, 1, "10.00", "2.00"));
        assertEquals(1, queries.pendientes(buyer.getId()).size());
        assertTrue(queries.pendientes(seller.getId()).isEmpty());

        Long pendingBuyId = pendingBuy.getId();
        Long sellerId = seller.getId();
        assertThrows(OrdenException.class,
                () -> cancellations.cancelar(pendingBuyId, sellerId));
        cancellations.cancelar(pendingBuy.getId(), buyer.getId());
        assertTrue(queries.pendientes(buyer.getId()).isEmpty());
        assertEquals(0, user(buyer.getId()).getCreditosDisponibles()
                .compareTo(new BigDecimal("100.00")));

        crearVenta(request(seller, 2, "10.00", "0.00"));
        crearCompra(request(buyer, 2, "10.00", "0.00"));
        assertEquals(1, queries.ejecutadas(buyer.getId()).size());
        assertEquals(1, queries.ejecutadas(seller.getId()).size());
        assertTrue(queries.ejecutadas(buyerTwoId()).isEmpty());
    }

    @Test
    void unaCompraConDescuentoTieneUnPrecioLiquidadoMenorAlDeLaContraparte() {
        UserEntity superuser = userWithStrategy("superuser");
        holdings.save(new HoldingEntity(superuser, player, 2));

        Orden compra = crearCompra(request(buyer, 1, "1.00", "0.00"));
        assertEquals(EstadoOrden.EJECUTADA, compra.getEstado());
        invitacionService.invitar(buyer.getId(), "antonio@example.com");
        UserEntity invitado = userWithStrategy("antonio");

        Orden compraDeBeneficiado = crearCompra(request(invitado, 1, "1.00", "0.00"));
        Orden ventaDeContraparte = queries.ejecutadas(compraDeBeneficiado.getVendedorId())
            .stream().filter(orden -> Objects.equals(orden.getCompradorId(), invitado.getId())).findFirst().orElseThrow();

        assertEquals(invitado.getId(), ventaDeContraparte.getCompradorId());
        assertNotEquals(compraDeBeneficiado.getPrecioLiquidado(), ventaDeContraparte.getPrecioLiquidado());
        assertEquals(0.95f, compraDeBeneficiado.getPrecioLiquidado().floatValue());
        assertEquals(1.00f, ventaDeContraparte.getPrecioLiquidado().floatValue());
    }

    @Test
    void habiendoDosComprasPendientesSoloSeAplicaDescuentoALaPrimeraEnEjecutarse() {
        UserEntity superuser = userWithStrategy("superuser");
        holdings.save(new HoldingEntity(superuser, player, 4));
        crearCompra(request(buyer, 4, "1.00", "0.00"));
        invitacionService.invitar(buyer.getId(), "antonio@example.com");
        UserEntity invitado = userWithStrategy("antonio");
        Orden compraDeBeneficiadoPendiente = crearCompra(request(invitado, 1, "1.00", "0.00"));
        Orden compraDeBeneficiadoPendiente2 = crearCompra(request(invitado, 2, "2.00", "0.00"));

        Orden ventaInvitador = crearVenta(request(buyer, 1, "1.00", "0.00"));
        Orden ventaInvitador2 = crearVenta(request(buyer, 2, "2.00", "0.00"));

        OrdenEntity compraBeneficiadoLiquidada = orders.findById(compraDeBeneficiadoPendiente.getId()).orElseThrow();
        OrdenEntity compraBeneficiadoLiquidada2 = orders.findById(compraDeBeneficiadoPendiente2.getId()).orElseThrow();

        assertEquals(1.00f, ventaInvitador.getPrecioLiquidado().floatValue());
        assertEquals(4.00f, ventaInvitador2.getPrecioLiquidado().floatValue());
        assertNotEquals(compraBeneficiadoLiquidada.getPrecioLiquidado(), ventaInvitador.getPrecioLiquidado());
        assertEquals(compraBeneficiadoLiquidada2.getPrecioLiquidado(), ventaInvitador2.getPrecioLiquidado());
        assertEquals(0.95f, compraBeneficiadoLiquidada.getPrecioLiquidado().floatValue());
        assertEquals(4.00f, compraBeneficiadoLiquidada2.getPrecioLiquidado().floatValue());
    }

    private Long buyerTwoId() {
        return userWithStrategy("unrelated_user").getId();
    }

    private CrearOrdenRequest request(UserEntity owner, int quantity, String price, String tolerance) {
        return new CrearOrdenRequest(owner.getId(), player.getId(), quantity,
                new BigDecimal(price), new BigDecimal(tolerance));
    }

    private Orden crearCompra(CrearOrdenRequest request) {
        return buys.crear(request.usuarioId(), request.playerId(), request.quantity(),
                request.unitPrice(), request.tolerance());
    }

    private Orden crearVenta(CrearOrdenRequest request) {
        return sells.crear(request.usuarioId(), request.playerId(), request.quantity(),
                request.unitPrice(), request.tolerance());
    }

    private UserEntity userWithStrategy(String name) {
        authService.register(name, name + "@example.com", "password");
        UserEntity user = users.findByNombreIgnoreCase(name).orElseThrow();
        Map<Metric, BigDecimal> weights = new EnumMap<>(Metric.class);
        weights.put(Metric.GOALS, BigDecimal.valueOf(30));
        weights.put(Metric.ASSISTS, BigDecimal.valueOf(25));
        weights.put(Metric.PASS_SUCCESS_PERCENTAGE, BigDecimal.valueOf(15));
        weights.put(Metric.AERIALS_WON, BigDecimal.valueOf(15));
        weights.put(Metric.TIMES_MAN_OF_THE_MATCH, BigDecimal.valueOf(15));
        strategies.save(new StrategyConfigEntity(user, StrategyType.ESTRATEGIA_A,
                valuationMapper.write(weights), StrategyStatus.ACTUAL, Instant.now()));
        return user;
    }

    private PlayerEntity createPlayer() {
        TeamEntity team = teams.save(new TeamEntity(1L, "Order Team"));
        LeagueEntity league = leagues.save(new LeagueEntity(1L, "Order League", "Test"));
        return players.save(new PlayerEntity(1L, "Order Player", team, league, 25, 180, 75,
                "Defender", 10, 900, 2, 1, 0, 0, 1.5f, 85f, 3f, 1));
    }

    private UserEntity user(Long id) {
        return users.findById(id).orElseThrow();
    }

    private void clean() {
        orders.deleteAll();
        valuationHistory.deleteAll();
        holdings.deleteAll();
        strategies.deleteAll();
        apiKeys.deleteAll();
        players.deleteAll();
        teams.deleteAll();
        leagues.deleteAll();
        users.deleteAll();
        invitationRepository.deleteAll();
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrumpido mientras se iniciaba la operación concurrente", exception);
        }
    }
}
