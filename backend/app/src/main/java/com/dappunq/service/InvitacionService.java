package com.dappunq.service;

import com.dappunq.dto.InvitacionRequestDTO;

public interface InvitacionService {
    String invitar(Long invitadorId, InvitacionRequestDTO request);
}
