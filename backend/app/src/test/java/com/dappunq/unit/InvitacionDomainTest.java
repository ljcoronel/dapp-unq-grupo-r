package com.dappunq.unit;

import com.dappunq.model.invitacion.BeneficioCompra;
import com.dappunq.model.invitacion.EmailNormalizado;
import com.dappunq.model.invitacion.EstadoBeneficio;
import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.Invitacion;
import com.dappunq.model.invitacion.TipoBeneficio;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvitacionDomainTest {
    @Test
    void normalizaCorreoConTrimYMinusculas() {
        assertEquals("invitado@ejemplo.com",
                EmailNormalizado.normalizar("  Invitado@Ejemplo.COM ").valor());
    }

    @Test
    void invitacionSoloPuedeAtribuirseTrasSerEnviada() {
        Invitacion invitacion = pendingInvitation();
        assertThrows(IllegalStateException.class, () -> invitacion.aceptar(20L));
        invitacion.marcarEnviada(LocalDateTime.now());
        invitacion.aceptar(20L);
        assertEquals(EstadoInvitacion.ACEPTADA, invitacion.getEstado());
    }

    @Test
    void beneficioSeConsumeUnaVezPorOrden() {
        BeneficioCompra benefit = new BeneficioCompra(null, 1L, 20L, TipoBeneficio.INVITADO,
                EstadoBeneficio.DISPONIBLE, LocalDateTime.now(), null);
        benefit.consumir(100L);
        assertEquals(EstadoBeneficio.CONSUMIDO, benefit.getEstado());
        assertThrows(IllegalStateException.class, () -> benefit.consumir(101L));
    }

    private Invitacion pendingInvitation() {
        return new Invitacion(null, 10L, " Invitado@Ejemplo.COM ",
                EmailNormalizado.normalizar(" Invitado@Ejemplo.COM "),
                EstadoInvitacion.PENDIENTE_ENVIO, LocalDateTime.now(), null, null);
    }
}
