package com.dappunq.service;

import com.dappunq.adapter.InvitationMailSender;
import com.dappunq.dto.InvitacionResponse;
import com.dappunq.exception.UserNotFoundException;
import com.dappunq.model.EmailNormalizer;
import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.Invitacion;
import com.dappunq.model.invitacion.exception.InvitacionDuplicadaException;
import com.dappunq.model.invitacion.exception.InvitacionNoElegibleException;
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
import java.util.List;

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
    public String invitar(Long invitadorId, String emailInvitado) {
        if (invitadorId == null || invitadorId <= 0) {
            throw new UserNotFoundException();
        }
        if (users.findById(invitadorId).isEmpty()) {
            throw new UserNotFoundException();
        }
        boolean eligible = orders.findEjecutadasByUsuario(invitadorId).stream()
                .anyMatch(order -> order.getTipoOperacion() == TipoOperacionOrden.COMPRA);
        if (!eligible) {
            throw new InvitacionNoElegibleException();
        }

        String normalized = EmailNormalizer.normalize(emailInvitado);
        if (invitations.findByEmail(normalized).isPresent()) {
            throw new InvitacionDuplicadaException();
        }

        Invitacion invitation = new Invitacion(null, invitadorId, normalized,
                EstadoInvitacion.PENDIENTE_ENVIO,
                LocalDateTime.now(ZoneOffset.UTC), null, null);
        Invitacion saved;
        try {
            saved = invitations.save(invitation);
        } catch (DataIntegrityViolationException _) {
            throw new InvitacionDuplicadaException();
        }

        try {
            mailSender.sendPlainText(normalized, "Te invitamos a DappFC",
                    "Registrate en DappFC: http://localhost:5173/");
            saved.marcarEnviada(java.time.LocalDateTime.now(ZoneOffset.UTC));
            invitations.save(saved);
        } catch (RuntimeException _) {
            saved.marcarFallida();
            invitations.save(saved);
            throw new MailInvitacionException();
        }
        return "Invitación enviada.";
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvitacionResponse> findByInvitadorId(Long invitadorId) {
        return invitations.findAllByInvitadorId(invitadorId).stream()
            .map(invitation -> new InvitacionResponse(
                invitation.getEmailNormalizado(),
                invitation.getEstado(),
                invitation.getFechaEnvio()))
            .toList();
    }
}
