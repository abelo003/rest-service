package com.wizeline.core.repository;

import com.wizeline.core.entity.CartItemEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItemEntity, Long> {

    @Modifying
    @Transactional
    @Query("DELETE FROM CartItemEntity c WHERE c.cart.id = :cartId")
    void deleteByCartId(@Param("cartId") Long cartId);

}
