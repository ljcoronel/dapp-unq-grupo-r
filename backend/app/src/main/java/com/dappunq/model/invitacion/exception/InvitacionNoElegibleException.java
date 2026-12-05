package com.dappunq.model.invitacion.exception;

public class InvitacionNoElegibleException extends InvitacionException {
    public InvitacionNoElegibleException() {
        super("El usuario no puede enviar invitaciones");
    }
}
