package com.dappunq.exception;

public class DuplicateInvitationException extends RuntimeException {
    public DuplicateInvitationException() {
        super("Ya existe una invitación para ese correo electrónico");
    }
}
