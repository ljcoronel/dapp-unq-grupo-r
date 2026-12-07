package com.dappunq.service;

import com.dappunq.adapter.InvitationMailSender;
import com.dappunq.dto.InvitacionRequestDTO;
import com.dappunq.model.invitacion.EmailNormalizado;
import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.Invitacion;
import com.dappunq.model.invitacion.exception.InvitacionDuplicadaException;
import com.dappunq.model.invitacion.exception.InvitacionNoElegibleException;
import com.dappunq.model.invitacion.exception.InvitacionNoEncontradaException;
import com.dappunq.model.invitacion.exception.MailInvitacionException;
import com.dappunq.model.order.TipoOperacionOrden;
import com.dappunq.persistence.UserRepository;
import com.dappunq.persistence.invitacion.InvitationRepository;
import com.dappunq.persistence.order.OrdenRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class InvitacionServiceImpl implements InvitacionService {
    private final UserRepository users;
    private final OrdenRepository orders;
    private final InvitationRepository invitations;
    private final InvitationMailSender mailSender;

    public InvitacionServiceImpl(UserRepository users, OrdenRepository orders,
                                 InvitationRepository invitations,
                                 InvitationMailSender mailSender) {
        this.users = users;
        this.orders = orders;
        this.invitations = invitations;
        this.mailSender = mailSender;
    }

    @Transactional
    public String invitar(Long invitadorId, InvitacionRequestDTO request) {
        if (invitadorId == null || invitadorId <= 0) {
            throw new InvitacionNoEncontradaException();
        }
        if (users.findById(invitadorId).isEmpty()) {
            throw new InvitacionNoEncontradaException();
        }
        boolean eligible = orders.findEjecutadasByUsuario(invitadorId).stream()
                .anyMatch(order -> order.getTipoOperacion() == TipoOperacionOrden.COMPRA);
        if (!eligible) {
            throw new InvitacionNoElegibleException();
        }

        EmailNormalizado normalized = EmailNormalizado.normalizar(request.email());
        if (invitations.findByEmail(normalized).isPresent()) {
            throw new InvitacionDuplicadaException();
        }

        Invitacion invitation = new Invitacion(null, invitadorId, request.email(), normalized,
                EstadoInvitacion.PENDIENTE_ENVIO,
                LocalDateTime.now(ZoneOffset.UTC), null, null);
        Invitacion saved;
        try {
            saved = invitations.save(invitation);
        } catch (DataIntegrityViolationException _) {
            throw new InvitacionDuplicadaException();
        }

        try {
            mailSender.sendPlainText(normalized.valor(), "Te invitamos a DappUNQ",
                    "Registrate en DappUNQ: http://localhost:5173/");
            saved.marcarEnviada(java.time.LocalDateTime.now(ZoneOffset.UTC));
            invitations.save(saved);
        } catch (RuntimeException _) {
            saved.marcarFallida();
            invitations.save(saved);
            throw new MailInvitacionException();
        }
        return "Invitación enviada.";
    }
}
