package com.dappunq.service;

import com.dappunq.dto.AuthResult;
import com.dappunq.dto.LoginRequestDTO;
import com.dappunq.dto.RegistrationRequestDTO;
import com.dappunq.dto.UserResponseDTO;
import com.dappunq.exception.InvalidCredentialsException;
import com.dappunq.exception.UserAlreadyExistsException;
import com.dappunq.model.User;
import com.dappunq.model.invitacion.BeneficioCompra;
import com.dappunq.model.invitacion.EmailNormalizado;
import com.dappunq.model.invitacion.EstadoBeneficio;
import com.dappunq.model.invitacion.EstadoInvitacion;
import com.dappunq.model.invitacion.TipoBeneficio;
import com.dappunq.persistence.invitacion.BenefitRepository;
import com.dappunq.persistence.invitacion.InvitationRepository;
import com.dappunq.persistence.UserRepository;
import com.dappunq.security.JwtService;
import com.dappunq.security.UserPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final InvitationRepository invitations;
    private final BenefitRepository benefits;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                           InvitationRepository invitations, BenefitRepository benefits) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.invitations = invitations;
        this.benefits = benefits;
    }

    @Transactional(readOnly = true)
    public AuthResult login(LoginRequestDTO request) {
        String nombre = normalizeName(request.nombre());
        User user = userRepository.findByNombreIgnoreCase(nombre)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new AuthResult(new UserResponseDTO(user.getNombre()), jwtService.generateToken(new UserPrincipal(user)));
    }

    @Transactional
    public UserResponseDTO register(RegistrationRequestDTO request) {
        String nombre = normalizeName(request.nombre());
        if (userRepository.findByNombreIgnoreCase(nombre).isPresent()) {
            throw new UserAlreadyExistsException();
        }

        User user = new User(null, nombre, request.email(), passwordEncoder.encode(request.password()));
        userRepository.save(user);

        invitations.findSentByEmail(EmailNormalizado.normalizar(request.email()))
                .ifPresent(invitation -> {
                    if (invitation.getInvitadoId() == null) {
                        invitation.aceptar(user.getId());
                        invitations.save(invitation);
                        benefits.save(new BeneficioCompra(null, invitation.getId(), user.getId(),
                                TipoBeneficio.INVITADO, EstadoBeneficio.DISPONIBLE,
                                java.time.LocalDateTime.now(), null));
                    }
                });
        return new UserResponseDTO(user.getNombre());
    }

    private String normalizeName(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        String normalized = nombre.trim();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        return normalized;
    }
}
