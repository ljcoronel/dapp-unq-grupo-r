package com.dappunq.service.order;

import com.dappunq.model.order.Orden;
import com.dappunq.model.order.TipoOperacionOrden;
import com.dappunq.model.order.exception.CodigoErrorOrden;
import com.dappunq.model.order.exception.OrdenException;
import com.dappunq.model.invitacion.BeneficioCompra;
import com.dappunq.model.invitacion.EstadoBeneficio;
import com.dappunq.model.invitacion.TipoBeneficio;
import com.dappunq.persistence.invitacion.BenefitRepository;
import com.dappunq.persistence.invitacion.InvitationRepository;
import com.dappunq.persistence.order.OrdenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneOffset;

@Service
public class OrderSettlementService {
    private final OrdenRepository orders;
    private final OrderAssetService assets;
    private final BenefitRepository benefits;
    private final InvitationRepository invitations;

    public OrderSettlementService(OrdenRepository orders, OrderAssetService assets,
                                  BenefitRepository benefits, InvitationRepository invitations) {
        this.orders = orders;
        this.assets = assets;
        this.benefits = benefits;
        this.invitations = invitations;
    }

    @Transactional
    public void liquidar(Orden base, Orden contraparte) {
        if (!base.compatibleCon(contraparte)) {
            throw new OrdenException(CodigoErrorOrden.ORDEN_INVALIDA,
                    "Las órdenes dejaron de ser compatibles");
        }
        Orden compra = base.getTipoOperacion() == TipoOperacionOrden.COMPRA ? base : contraparte;
        Orden venta = base.getTipoOperacion() == TipoOperacionOrden.VENTA ? base : contraparte;
        BigDecimal precioTotal = Orden.precioDeLiquidacion(base, contraparte);
        Instant ahora = Instant.now();

        // TODO: podría hacer un método especializado para conseguir este booleano
        boolean hasPriorPurchase = orders.findEjecutadasByUsuario(compra.getUsuarioId()).stream()
                .anyMatch(order -> order.getTipoOperacion() == TipoOperacionOrden.COMPRA);

        BigDecimal importeComprador = precioTotal;
        var available = benefits.findOldestAvailableForUpdate(compra.getUsuarioId());
        if (available.isPresent()) {
            BeneficioCompra benefit = available.get();
            benefit.consumir(compra.getId());
            benefits.save(benefit);
            importeComprador = precioTotal.multiply(new BigDecimal("0.95"))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        compra.ejecutarConPrecioDeReferencia(compra.getUsuarioId(), venta.getUsuarioId(),
            importeComprador, precioTotal, ahora);
        venta.ejecutar(compra.getUsuarioId(), venta.getUsuarioId(), precioTotal, ahora);
        orders.save(compra);
        orders.save(venta);

        assets.liquidar(compra, venta, precioTotal, importeComprador);

        invitations.findAcceptedByInvitadoId(compra.getUsuarioId()).ifPresent(invitation -> {
            if (!hasPriorPurchase) {
                benefits.save(new BeneficioCompra(null, invitation.getId(), invitation.getInvitadorId(),
                        TipoBeneficio.INVITADOR, EstadoBeneficio.DISPONIBLE,
                        LocalDateTime.now(ZoneOffset.UTC), null));
            }
        });
    }
}
