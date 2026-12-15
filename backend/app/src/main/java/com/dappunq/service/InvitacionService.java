package com.dappunq.service;

import com.dappunq.dto.InvitacionResponse;

import java.util.List;

public interface InvitacionService {
    String invitar(Long invitadorId, String emailInvitado);
    List<InvitacionResponse> findByInvitadorId(Long invitadorId);
}
