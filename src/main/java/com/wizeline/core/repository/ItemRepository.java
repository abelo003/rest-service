package com.wizeline.core.repository;

import java.util.List;
import java.util.Set;

import com.wizeline.core.entity.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemRepository extends JpaRepository<ItemEntity, Long> {

    // Resuelve PROBLEMA 3 — carga TODOS los items que necesitas
    // en UNA sola query con IN clause en lugar de N queries
    @Query("SELECT i FROM ItemEntity i WHERE i.id IN :ids")
    List<ItemEntity> findAllByIdIn(@Param("ids") Set<Long> ids);

}
