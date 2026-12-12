package com.dappunq.service.order;

import com.dappunq.model.order.Orden;
import com.dappunq.model.order.TipoOperacionOrden;
import com.dappunq.persistence.order.OrdenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CrearOrdenVentaService {
    private final OrderAssetService assets;
    private final OrdenRepository orders;
    private final OrderMatchingService matching;

    public CrearOrdenVentaService(OrderAssetService assets, OrdenRepository orders,
                                  OrderMatchingService matching) {
        this.assets = assets;
        this.orders = orders;
        this.matching = matching;
    }

    @Transactional
    public Orden crear(Long usuarioId, Long playerId, Integer quantity,
                       BigDecimal unitPrice, BigDecimal tolerance) {
        assets.bloquearJugador(playerId);
        assets.validarUsuario(usuarioId);
        assets.validarEstrategiaActiva(usuarioId);
        Orden orden = Orden.crear(usuarioId, TipoOperacionOrden.VENTA,
                playerId, quantity, unitPrice, tolerance);
        assets.reservar(orden);
        orden = orders.save(orden);
        matching.intentarCoincidencia(orden);
        return orders.findById(orden.getId()).orElseThrow();
    }
}
