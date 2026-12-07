package com.dappunq.service;

import com.dappunq.dto.AuthResult;
import com.dappunq.dto.UserResponseDTO;
import com.dappunq.exception.InvalidCredentialsException;
import com.dappunq.exception.UserAlreadyExistsException;
import com.dappunq.model.User;
import com.dappunq.model.invitacion.BeneficioCompra;
import com.dappunq.model.invitacion.EmailNormalizado;
import com.dappunq.model.invitacion.EstadoBeneficio;
import com.dappunq.model.invitacion.TipoBeneficio;
import com.dappunq.persistence.invitacion.BenefitRepository;
import com.dappunq.persistence.invitacion.InvitationRepository;
import com.dappunq.persistence.UserRepository;
import com.dappunq.security.JwtService;
import com.dappunq.security.UserPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;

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
    public AuthResult login(String nombre, String password) {
        String nombreNormalizado = normalizeName(nombre);
        User user = userRepository.findByNombreIgnoreCase(nombreNormalizado)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new AuthResult(new UserResponseDTO(user.getNombre()), jwtService.generateToken(new UserPrincipal(user)));
    }

    @Transactional
    public UserResponseDTO register(String nombre, String email, String password) {
        String nombreNormalizado = normalizeName(nombre);
        if (userRepository.findByNombreIgnoreCase(nombreNormalizado).isPresent()) {
            throw new UserAlreadyExistsException();
        }

        User user = new User(null, nombreNormalizado, email, passwordEncoder.encode(password));
        userRepository.save(user);

        invitations.findSentByEmail(EmailNormalizado.normalizar(email))
                .ifPresent(invitation -> {
                    if (invitation.getInvitadoId() == null) {
                        invitation.aceptar(user.getId());
                        invitations.save(invitation);
                        benefits.save(new BeneficioCompra(null, invitation.getId(), user.getId(),
                                TipoBeneficio.INVITADO, EstadoBeneficio.DISPONIBLE,
                                java.time.LocalDateTime.now(ZoneOffset.UTC), null));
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
