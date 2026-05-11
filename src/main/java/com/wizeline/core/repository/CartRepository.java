package com.wizeline.core.repository;

import java.util.Optional;

import com.wizeline.core.entity.CartEntity;
import com.wizeline.core.entity.UserProfileEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface CartRepository extends JpaRepository<CartEntity, Long> {

    Optional<CartEntity> findByUserProfileEntity(UserProfileEntity user);

    @Query("""
        SELECT c 
        FROM CartEntity c 
            LEFT JOIN FETCH c.items i 
            LEFT JOIN FETCH i.item 
        WHERE c.id = :cartId
    """)
    Optional<CartEntity> findCartWithItems(@Param("cartId") Long cartId);



}
