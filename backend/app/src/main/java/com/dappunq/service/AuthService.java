package com.dappunq.service;

import com.dappunq.dto.AuthResult;
import com.dappunq.dto.UserResponseDTO;

public interface AuthService {

    AuthResult login(String nombre, String password);

    UserResponseDTO register(String nombre, String email, String password);
}
