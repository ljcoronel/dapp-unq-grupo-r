package com.dappunq.persistence;

import com.dappunq.model.User;
import com.dappunq.model.EmailNormalizer;
import com.dappunq.model.order.SaldoCreditos;
import com.dappunq.persistence.entities.UserEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final JpaUserEntityRepository jpaUserEntityRepository;
    private final UserMapper userMapper;

    public UserRepositoryImpl(JpaUserEntityRepository jpaUserEntityRepository, UserMapper userMapper) {
        this.jpaUserEntityRepository = jpaUserEntityRepository;
        this.userMapper = userMapper;
    }

    @Override
    public User save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        UserEntity entity;
        if (user.getId() != null) {
            Optional<UserEntity> existingOpt = jpaUserEntityRepository.findById(user.getId());
            if (existingOpt.isPresent()) {
                entity = existingOpt.get();
                entity.setNombre(user.getNombre());
                entity.setEmail(user.getEmail());
                entity.setPasswordHash(user.getPasswordHash());
            } else {
                entity = userMapper.toEntity(user);
            }
        } else {
            entity = userMapper.toEntity(user);
        }
        UserEntity savedEntity = jpaUserEntityRepository.save(entity);
        User savedUser = userMapper.toDomain(savedEntity);
        if (user.getId() == null && savedUser != null && savedUser.getId() != null) {
            user.setId(savedUser.getId());
        }
        return savedUser;
    }

    @Override
    public Optional<User> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return jpaUserEntityRepository.findById(id).map(userMapper::toDomain);
    }

    @Override
    public Optional<SaldoCreditos> findSaldoCreditosById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return jpaUserEntityRepository.findById(id)
                .map(user -> new SaldoCreditos(user.getCreditosDisponibles(), user.getCreditosBloqueados()));
    }

    @Override
    public Optional<User> findByNombreIgnoreCase(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return Optional.empty();
        }
        return jpaUserEntityRepository.findByNombreIgnoreCase(nombre.trim()).map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return jpaUserEntityRepository.findByNormalizedEmail(EmailNormalizer.normalize(email))
                .map(userMapper::toDomain);
    }

    @Override
    public long countRegisteredUsers() {
        return jpaUserEntityRepository.count();
    }
}
