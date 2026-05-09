package com.wizeline.core.service;

import java.nio.file.attribute.UserPrincipalNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.wizeline.core.CreateUserRequest;
import com.wizeline.core.dto.UserResponse;
import com.wizeline.core.entity.UserEntity;
import com.wizeline.core.mapper.UserMapper;
import com.wizeline.core.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserResponse createUser(CreateUserRequest request) {
        // Validar email único
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists");
        }

        // Mapear y hashear password
        UserEntity user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.password()));

        UserEntity saved = userRepository.save(user);
        log.info("User created with id: {}", saved.getId());

        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) throws UserPrincipalNotFoundException {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserPrincipalNotFoundException("User not found with id: "+ id));
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> findAll(Pageable pageable) {
        return userRepository.findByActive(true, pageable)
                .map(userMapper::toResponse);
    }

}
