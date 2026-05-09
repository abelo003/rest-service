package com.wizeline.core.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.wizeline.core.dto.OrderSummary;
import com.wizeline.core.entity.OrderEntity;
import com.wizeline.core.enums.OrderStatus;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    // ── INNER JOIN ────────────────────────────────────────────
    // Solo órdenes que TIENEN customer (siempre en este modelo,
    // pero ilustra el concepto)
    @Query("SELECT o FROM OrderEntity o " +
            "JOIN o.customer c " +
            "WHERE c.city = :city")
    List<OrderEntity> findByCustomerCity(@Param("city") String city);


    // ── LEFT JOIN ─────────────────────────────────────────────
    // TODAS las órdenes, con o sin items
    // (útil si items pudiera ser opcional)
    @Query("SELECT DISTINCT o FROM OrderEntity o " +
            "LEFT JOIN o.items i " +
            "WHERE o.status = :status")
    List<OrderEntity> findByStatusWithItems(@Param("status") OrderStatus status);


    // ── JOIN FETCH — soluciona N+1 ────────────────────────────
    // Carga Order + Customer + Items en UNA sola query
    // Sin esto: 1 query para orders + N para customers + N para items
    @Query("SELECT DISTINCT o FROM OrderEntity o " +
            "JOIN FETCH o.customer " +
            "JOIN FETCH o.items " +
            "WHERE o.status = :status")
    List<OrderEntity> findByStatusFetchAll(@Param("status") OrderStatus status);


    // ── JOIN con proyección (DTO) ─────────────────────────────
    // Traer solo los campos necesarios, no la entidad completa
//    @Query("SELECT new com.walmart.demo.dto.OrderSummary(" +
//            "o.id, o.symbol, o.totalAmount, c.name) " +
//            "FROM OrderEntity o " +
//            "JOIN o.customer c " +
//            "WHERE o.totalAmount > :minAmount")
//    List<OrderSummary> findExpensiveOrders(@Param("minAmount") BigDecimal minAmount);


    // ── JOIN con agregación ───────────────────────────────────
    @Query("SELECT c.name, COUNT(o), SUM(o.totalAmount) " +
            "FROM OrderEntity o " +
            "JOIN o.customer c " +
            "GROUP BY c.id, c.name " +
            "ORDER BY SUM(o.totalAmount) DESC")
    List<Object[]> findCustomerOrderStats();


    // ── Método nativo con JOIN para queries muy complejas ─────
    @Query(value = """
        SELECT o.id, o.symbol, o.total_amount, c.name as customer_name,
               COUNT(oi.id) as item_count
        FROM orders o
        INNER JOIN customers c ON o.customer_id = c.id
        LEFT JOIN order_items oi ON oi.order_id = o.id
        WHERE o.created_at >= :from
        GROUP BY o.id, o.symbol, o.total_amount, c.name
        HAVING COUNT(oi.id) > :minItems
        """, nativeQuery = true)
    List<Object[]> findOrdersWithMinItems(
            @Param("from") LocalDateTime from,
            @Param("minItems") int minItems);

}
