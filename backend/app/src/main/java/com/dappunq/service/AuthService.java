package com.dappunq.service;

import com.dappunq.dto.AuthResult;
import com.dappunq.dto.LoginRequestDTO;
import com.dappunq.dto.RegistrationRequestDTO;
import com.dappunq.dto.UserResponseDTO;

public interface AuthService {

    AuthResult login(LoginRequestDTO request);

    UserResponseDTO register(RegistrationRequestDTO request);
}
