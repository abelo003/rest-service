package com.wizeline.core.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.wizeline.core.entity.CustomerEntity;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    // EntityGraph — alternativa a JOIN FETCH, más flexible
    // Define qué relaciones cargar sin modificar la query
    @EntityGraph(attributePaths = {"orders", "orders.items"})
    Optional<CustomerEntity> findWithOrdersById(Long id);

    // Buscar customers con al menos N órdenes — JOIN con condición
    @Query("SELECT DISTINCT c FROM CustomerEntity c " + // <-- Corregido aquí
            "JOIN c.orders o " +
            "WHERE o.status = 'APPROVED' " +
            "GROUP BY c " +
            "HAVING COUNT(o) >= :minOrders")
    List<CustomerEntity> findActiveCustomers(@Param("minOrders") long minOrders);

}
