package com.dappunq.service;

import com.dappunq.dto.UserResponseDTO;
import com.dappunq.exception.UserNotFoundException;
import com.dappunq.model.User;
import com.dappunq.model.order.SaldoCreditos;
import com.dappunq.persistence.UserRepository;
import com.dappunq.security.UserPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(UserNotFoundException::new);
        return new UserResponseDTO(user.getNombre());
    }

    @Transactional(readOnly = true)
    public SaldoCreditos findSaldoCreditosById(Long id) {
        return userRepository.findSaldoCreditosById(id)
                .orElseThrow(UserNotFoundException::new);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByNombreIgnoreCase(username)
                .map(UserPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}
