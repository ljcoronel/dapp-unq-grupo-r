package com.dappunq.service;

import com.dappunq.adapter.InvitationMailSender;
import com.dappunq.dto.InvitacionResponse;
import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.Invitacion;
import com.dappunq.persistence.UserRepository;
import com.dappunq.persistence.invitacion.InvitationRepository;
import com.dappunq.persistence.order.OrdenRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InvitacionServiceImplTest {
    @Test
    void findByInvitadorIdReturnsEveryInvitationAsResponse() {
        var users = mock(UserRepository.class);
        var orders = mock(OrdenRepository.class);
        var invitations = mock(InvitationRepository.class);
        var mailSender = mock(InvitationMailSender.class);
        var service = new InvitacionServiceImpl(users, orders, invitations, mailSender);
        var createdAt = LocalDateTime.of(2026, 12, 1, 10, 0);
        var sentAt = createdAt.plusMinutes(1);
        var sent = new Invitacion(1L, 7L, "guest@example.com", EstadoInvitacion.ENVIADA,
                createdAt, sentAt, null);
        var accepted = new Invitacion(2L, 7L, "another@example.com", EstadoInvitacion.ACEPTADA,
                createdAt.plusDays(1), sentAt.plusDays(1), 12L);
        when(invitations.findAllByInvitadorId(7L)).thenReturn(List.of(sent, accepted));

        List<InvitacionResponse> result = service.findByInvitadorId(7L);

        assertEquals(2, result.size());
        assertEquals(new InvitacionResponse("guest@example.com", EstadoInvitacion.ENVIADA,
                sentAt), result.get(0));
        assertEquals(new InvitacionResponse("another@example.com", EstadoInvitacion.ACEPTADA,
                sentAt.plusDays(1)), result.get(1));
        verify(invitations).findAllByInvitadorId(7L);
    }

    @Test
    void findByInvitadorIdReturnsAnEmptyListWhenThereAreNoInvitations() {
        var users = mock(UserRepository.class);
        var orders = mock(OrdenRepository.class);
        var invitations = mock(InvitationRepository.class);
        var mailSender = mock(InvitationMailSender.class);
        var service = new InvitacionServiceImpl(users, orders, invitations, mailSender);
        when(invitations.findAllByInvitadorId(99L)).thenReturn(List.of());

        List<InvitacionResponse> result = service.findByInvitadorId(99L);

        assertEquals(List.of(), result);
        verify(invitations).findAllByInvitadorId(99L);
    }
}
