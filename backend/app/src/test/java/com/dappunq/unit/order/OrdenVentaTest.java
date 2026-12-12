package com.dappunq.unit.order;

import com.dappunq.model.order.Orden;
import com.dappunq.model.order.TipoOperacionOrden;
import com.dappunq.model.order.exception.OrdenException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class OrdenVentaTest {

    @Test
    void elPrecioMinimoTotalDeUnaOrdenDeVentaIncluyeTolerancia() {
        Orden venta = Orden.crear(2L, TipoOperacionOrden.VENTA, 8L, 4,
            new BigDecimal("10.00"), new BigDecimal("2.00"));

        BigDecimal precioMinimoTotal = venta.precioMinimoTotal();

        assertEquals(38, precioMinimoTotal.intValueExact());
    }

    @Test
    void elPrecioMaximoTotalDeUnaOrdenDeVentaNoIncluyeTolerancia() {
        Orden venta = Orden.crear(2L, TipoOperacionOrden.VENTA, 8L, 4,
            new BigDecimal("10.00"), new BigDecimal("2.00"));

        BigDecimal precioMaximoTotal = venta.precioMaximoTotal();

        assertEquals(40, precioMaximoTotal.intValueExact());
    }

    @Test
    void ventaNoPermitePrecioNegativo() {
        BigDecimal precioInvalido = new BigDecimal("-1.00");
        assertThrows(OrdenException.class, () -> Orden.crear(2L, TipoOperacionOrden.VENTA, 8L, 1,
            precioInvalido, BigDecimal.ZERO));
    }

    @Test
    void ventaEsCompatibleConCompraSiSusPreciosTotalesSeIntersecan() {
        Orden venta = Orden.crear(2L, TipoOperacionOrden.VENTA, 8L, 4,
            new BigDecimal("12.00"), BigDecimal.ZERO);
        Orden compra = Orden.crear(1L, TipoOperacionOrden.COMPRA, 8L, 4,
            new BigDecimal("12.00"), BigDecimal.ZERO);

        assertTrue(venta.compatibleCon(compra));
        assertTrue(compra.compatibleCon(venta));

        Orden ventaTolerante = Orden.crear(2L, TipoOperacionOrden.VENTA, 8L, 1,
            new BigDecimal("12.00"), new BigDecimal("2.00"));
        Orden compraTolerante = Orden.crear(1L, TipoOperacionOrden.COMPRA, 8L, 1,
            new BigDecimal("10.00"), BigDecimal.ZERO);

        assertTrue(ventaTolerante.compatibleCon(compraTolerante));
        assertTrue(compraTolerante.compatibleCon(ventaTolerante));
    }

    @Test
    void elPrecioDeLiquidacionEsElMasBajoEnElRango() {
        Orden ventaTolerante = Orden.crear(2L, TipoOperacionOrden.VENTA, 8L, 2,
            new BigDecimal("12.00"), new BigDecimal("2.00"));
        Orden compraTolerante = Orden.crear(1L, TipoOperacionOrden.COMPRA, 8L, 2,
            new BigDecimal("11.00"), BigDecimal.ZERO);

        assertEquals(22, Orden.precioDeLiquidacion(ventaTolerante, compraTolerante).intValueExact());
        assertEquals(22, Orden.precioDeLiquidacion(compraTolerante, ventaTolerante).intValueExact());
    }

    @Test
    void rechazaAutoCoincidenciaYCancelacionDeOtraPersona() {
        Orden venta = Orden.crear(2L, TipoOperacionOrden.VENTA, 8L, 1,
                BigDecimal.ONE, BigDecimal.ZERO);
        Orden propia = Orden.crear(2L, TipoOperacionOrden.COMPRA, 8L, 1,
                BigDecimal.ONE, BigDecimal.ZERO);
        Instant now = Instant.now();
        assertFalse(venta.compatibleCon(propia));
        assertThrows(OrdenException.class, () -> venta.cancelar(1L, now));
    }

    @Test
    void rangosSinInterseccionNoSeEjecutan() {
        Orden compra = Orden.crear(1L, TipoOperacionOrden.COMPRA, 8L, 1,
                new BigDecimal("10.00"), new BigDecimal("1.00"));
        Orden venta = Orden.crear(2L, TipoOperacionOrden.VENTA, 8L, 1,
                new BigDecimal("20.00"), new BigDecimal("1.00"));

        assertFalse(compra.compatibleCon(venta));
    }

    @Test
    void noSePuedeCrearUnaOrdenDeVentaCuyoPrecioMinimoTotalSeaMenorACero() {
        BigDecimal unoComaCeroUno = new BigDecimal("1.01");

        assertDoesNotThrow(() -> Orden.crear(1L, TipoOperacionOrden.VENTA, 8L, 1,
            BigDecimal.ONE, BigDecimal.ONE));
        assertThrows(OrdenException.class, () -> Orden.crear(1L, TipoOperacionOrden.VENTA,
            8L, 1, BigDecimal.ONE, unoComaCeroUno));
    }
}
