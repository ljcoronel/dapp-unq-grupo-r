package com.dappunq.adapter;

public interface InvitationMailSender {
    void sendPlainText(String recipientEmail, String subject, String body);
}
