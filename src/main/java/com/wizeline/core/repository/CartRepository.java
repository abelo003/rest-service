package com.wizeline.core.repository;

import java.util.Optional;

import com.wizeline.core.entity.CartEntity;
import com.wizeline.core.entity.UserProfileEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartRepository extends JpaRepository<CartEntity, Long> {

    Optional<CartEntity> findByUserProfileEntity(UserProfileEntity user);

}
