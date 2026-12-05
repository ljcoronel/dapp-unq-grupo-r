package com.dappunq.model.invitacion.exception;

public class MailInvitacionException extends InvitacionException {
    public MailInvitacionException() {
        super("El proveedor de correo no pudo enviar la invitación");
    }
}
