package com.dappunq.model.invitacion.exception;

public class InvitacionDuplicadaException extends InvitacionException {
    public InvitacionDuplicadaException() {
        super("Ya existe una invitación para ese correo electrónico");
    }
}
