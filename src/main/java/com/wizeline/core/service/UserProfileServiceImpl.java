package com.wizeline.core.service;

import com.wizeline.core.dto.UserProfileDto;
import com.wizeline.core.entity.CartEntity;
import com.wizeline.core.entity.UserProfileEntity;
import com.wizeline.core.mapper.UserProfileMapper;
import com.wizeline.core.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserProfileMapper userProfileMapper;

    public UserProfileServiceImpl(UserProfileRepository userProfileRepository, UserProfileMapper userProfileMapper) {
        this.userProfileRepository = userProfileRepository;
        this.userProfileMapper = userProfileMapper;
    }

    @Override
    @Transactional
    public UserProfileDto createUserProfile(UserProfileDto userProfileDto) {
        userProfileRepository.findByEmail(userProfileDto.email()).ifPresent(u -> {
            throw new IllegalArgumentException("User with email " + u.getEmail() + " already exists.");
        });

        UserProfileEntity userProfile = userProfileMapper.toEntity(userProfileDto);

        // Crear un carrito vacío y asociarlo al nuevo usuario
        CartEntity cart = new CartEntity();
        cart.setUserProfileEntity(userProfile);
        userProfile.setCart(cart);

        UserProfileEntity savedUser = userProfileRepository.save(userProfile);
        return userProfileMapper.toDto(savedUser);
    }
}
