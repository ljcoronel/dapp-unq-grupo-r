package com.dappunq.unit.order;

import com.dappunq.model.order.EstadoOrden;
import com.dappunq.model.order.Orden;
import com.dappunq.model.order.TipoOperacionOrden;
import com.dappunq.model.order.exception.OrdenException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrdenCompraTest {

    @Test
    void elPrecioMinimoTotalDeUnaOrdenDeCompraNoIncluyeTolerancia() {
        Orden compra = Orden.crear(1L, TipoOperacionOrden.COMPRA, 8L, 4,
            new BigDecimal("10.00"), new BigDecimal("2.00"));

        BigDecimal precioMinimoTotal = compra.precioMinimoTotal();

        assertEquals(40, precioMinimoTotal.intValueExact());
    }

    @Test
    void elPrecioMaximoTotalDeUnaOrdenDeCompraIncluyeTolerancia() {
        Orden compra = Orden.crear(1L, TipoOperacionOrden.COMPRA, 8L, 4,
            new BigDecimal("10.00"), new BigDecimal("2.00"));

        BigDecimal precioMaximoTotal = compra.precioMaximoTotal();

        assertEquals(42, precioMaximoTotal.intValueExact());
    }

    @Test
    void compraRechazaCantidadMayorACien() {
        assertThrows(OrdenException.class, () -> Orden.crear(1L, TipoOperacionOrden.COMPRA, 9L, 101,
                BigDecimal.ONE, BigDecimal.ZERO));
    }

    @Test
    void compraRechazaPrecioMinimoTotalMenorACero() {
        BigDecimal menosUno = new BigDecimal("-1.00");

        assertThrows(OrdenException.class, () -> Orden.crear(1L, TipoOperacionOrden.COMPRA, 9L, 101,
            menosUno, BigDecimal.ZERO));
    }

    @Test
    void noSePuedeCancelarUnaOrdenDeCompraQueYaFueEjecutada() {
        Instant now = Instant.now();
        Orden compra = Orden.crear(1L, TipoOperacionOrden.COMPRA, 9L, 1,
            BigDecimal.ONE, BigDecimal.ZERO);
        compra.cancelar(1L, now);

        assertEquals(EstadoOrden.CANCELADA, compra.getEstado());
        assertThrows(OrdenException.class,
            () -> compra.ejecutar(1L, 2L, BigDecimal.ONE, now));
        assertFalse(compra.compatibleCon(Orden.crear(2L, TipoOperacionOrden.VENTA, 9L, 1,
            BigDecimal.ONE, BigDecimal.ZERO)));
    }
}
