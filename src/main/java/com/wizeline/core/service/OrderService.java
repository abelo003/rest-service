package com.wizeline.core.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.wizeline.core.dto.OrderResponse;
import com.wizeline.core.entity.OrderEntity;
import com.wizeline.core.enums.OrderStatus;
import com.wizeline.core.repository.CustomerRepository;
import com.wizeline.core.repository.OrderRepository;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    // ─────────────────────────────────────────────────────────────
    // DEMO 1 — EAGER: el JOIN se hace AUTOMÁTICAMENTE
    // customer es EAGER en Order (@ManyToOne default)
    // ─────────────────────────────────────────────────────────────
    public void demoEager(Long orderId) {
        // Esta query genera AUTOMÁTICAMENTE:
        // SELECT o.*, c.*
        // FROM orders o
        // INNER JOIN customers c ON o.customer_id = c.id  ← automático por EAGER
        // WHERE o.id = ?
        OrderEntity order = orderRepository.findById(orderId).orElseThrow();

        // ✅ Podemos acceder a customer SIN transacción activa
        // porque ya fue cargado con el INNER JOIN
        String customerName = order.getCustomer().getName(); // sin query extra
        log.info("EAGER — customer cargado automáticamente: {}", customerName);

        // ⚠️ PROBLEMA de EAGER: aunque no necesites el customer,
        // SIEMPRE se hace el JOIN y se carga en memoria
        // Con 10,000 órdenes → carga 10,000 customers aunque no los uses
    }


    // ─────────────────────────────────────────────────────────────
    // DEMO 2 — LAZY: el JOIN se hace SOLO cuando accedes
    // items es LAZY en Order
    // ─────────────────────────────────────────────────────────────
    @Transactional // necesitas transacción activa para LAZY
    public void demoLazy(Long orderId) {
        // Query 1: SELECT * FROM orders WHERE id = ?
        // (NO carga items todavía)
        OrderEntity order = orderRepository.findById(orderId).orElseThrow();
        log.info("LAZY — Order cargada, items AÚN NO cargados");

        // Query 2: SELECT * FROM order_items WHERE order_id = ?
        // Esta query se dispara AQUÍ, al acceder a items por primera vez
        int itemCount = order.getItems().size(); // ← trigger del lazy load
        log.info("LAZY — Items cargados al acceder: {}", itemCount);

        // ✅ Eficiente: si nunca accedes a items, nunca se hace la query
        // ⚠️ Trampa: si accedes fuera de @Transactional → LazyInitializationException
    }


    // ─────────────────────────────────────────────────────────────
    // DEMO 3 — LazyInitializationException — el error más común
    // ─────────────────────────────────────────────────────────────
    public OrderEntity demoLazyException(Long orderId) {
        // Sin @Transactional — la sesión JPA se cierra al terminar este método
        OrderEntity order = orderRepository.findById(orderId).orElseThrow();

        // ❌ LazyInitializationException aquí:
        // "could not initialize proxy - no Session"
        // La sesión JPA ya está cerrada, no puede hacer el lazy load
        // order.getItems().size(); ← CRASH

        return order;
        // Si el controller intenta acceder a order.getItems() → CRASH
        // Solución: usar DTO para no exponer la entidad fuera del @Transactional
    }


    // ─────────────────────────────────────────────────────────────
    // DEMO 4 — SOLUCIÓN CORRECTA: JOIN FETCH + DTO
    // ─────────────────────────────────────────────────────────────
    public OrderResponse findOrderComplete(Long orderId) {
        // Una sola query con JOIN FETCH — sin N+1, sin LazyInitializationException
        // SELECT o.*, c.*, i.*
        // FROM orders o
        // JOIN customers c ON o.customer_id = c.id
        // JOIN order_items i ON i.order_id = o.id
        // WHERE o.id = ?
        OrderEntity order = orderRepository.findByStatusFetchAll(OrderStatus.PENDING)
                .stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst()
                .orElseThrow();

        // Convierte a DTO DENTRO de la transacción — antes de que cierre la sesión
        return toResponse(order);
    }


    // ─────────────────────────────────────────────────────────────
    // DEMO 5 — N+1 PROBLEM vs JOIN FETCH
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public void demoNPlusOne() {
        // ❌ N+1 — genera 1 + N queries
        List<OrderEntity> orders = orderRepository.findAll(); // query 1
        orders.forEach(o -> {
            // Por cada orden: 1 query para customer (aunque sea EAGER, aquí ya está)
            // y 1 query para items (LAZY) = N queries adicionales
            log.info("Items: {}", o.getItems().size()); // query 2, 3, 4... N+1
        });
        // Con 1000 órdenes → 1001 queries 🔴
    }

    @Transactional
    public void demoJoinFetch() {
        // ✅ JOIN FETCH — genera exactamente 1 query
        List<OrderEntity> orders = orderRepository
                .findByStatusFetchAll(OrderStatus.PENDING);

        orders.forEach(o -> {
            // Items ya están en memoria — CERO queries adicionales
            log.info("Items: {}", o.getItems().size()); // sin query extra ✅
        });
        // Con 1000 órdenes → 1 sola query 🟢
    }


    // Mapper interno
    private OrderResponse toResponse(OrderEntity order) {
        return new OrderResponse(
                order.getId(),
                order.getSymbol(),
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getCustomer().getName(),   // seguro — ya cargado por JOIN FETCH
                order.getItems().stream()
                        .map(i -> new OrderResponse.ItemDto(
                                i.getProductName(), i.getQuantity(), i.getPrice()))
                        .collect(Collectors.toList())
        );
    }
}