package com.dappunq.service.order;

import com.dappunq.model.order.Orden;
import com.dappunq.model.order.TipoOperacionOrden;
import com.dappunq.persistence.order.OrdenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CrearOrdenCompraService {
    private final OrderAssetService assets;
    private final OrdenRepository orders;
    private final SuperuserLiquidityService superuserLiquidity;
    private final OrderMatchingService matching;

    public CrearOrdenCompraService(OrderAssetService assets, OrdenRepository orders,
                                   SuperuserLiquidityService superuserLiquidity,
                                   OrderMatchingService matching) {
        this.assets = assets;
        this.orders = orders;
        this.superuserLiquidity = superuserLiquidity;
        this.matching = matching;
    }

    @Transactional
    public Orden crear(Long usuarioId, Long playerId, Integer quantity,
                       BigDecimal unitPrice, BigDecimal tolerance) {
        assets.bloquearJugador(playerId);
        assets.validarUsuario(usuarioId);
        assets.validarEstrategiaActiva(usuarioId);
        Orden orden = Orden.crear(usuarioId, TipoOperacionOrden.COMPRA,
                playerId, quantity, unitPrice, tolerance);
        assets.reservar(orden);
        orden = orders.save(orden);
        if (!superuserLiquidity.intentarLiquidezPrioritaria(orden)) {
            matching.intentarCoincidencia(orden);
        }
        return orders.findById(orden.getId()).orElseThrow();
    }
}
