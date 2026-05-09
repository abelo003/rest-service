package com.wizeline.core.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.wizeline.core.dto.CreateCustomerRequest;
import com.wizeline.core.dto.CustomerResponse;
import com.wizeline.core.entity.CustomerEntity;
import com.wizeline.core.entity.OrderEntity;
import com.wizeline.core.mapper.CustomerMapper;
import com.wizeline.core.repository.CustomerRepository;
import com.wizeline.core.repository.OrderRepository;

import jakarta.validation.Valid;

// ─────────────────────────────────────────────────────────────────
// PASO 2 — Servicio con métodos @Async
// ─────────────────────────────────────────────────────────────────
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final CustomerMapper customerMapper;
//    private final EmailService emailService;
//    private final ReportService reportService;

    // ── CASO 1: Fire and Forget — no necesitas el resultado ──────
    // Usa el pool "notificationExecutor"
    @Async("notificationExecutor")
    public void sendWelcomeEmail(CustomerEntity customer) {
        // Corre en un hilo del notificationExecutor, no bloquea al caller
        log.info("[{}] Sending welcome email to: {}",
                Thread.currentThread().getName(), customer.getEmail());

//        try {
//            emailService.send(
//                    customer.getEmail(),
//                    "Welcome to Walmart!",
//                    "Hello " + customer.getName()
//            );
//            log.info("Welcome email sent to: {}", customer.getEmail());
//        } catch (Exception e) {
//            // Las excepciones en void @Async van al AsyncUncaughtExceptionHandler
//            log.error("Failed to send email to: {}", customer.getEmail(), e);
//            throw e;
//        }
    }


    // ── CASO 2: @Async con resultado — devuelve CompletableFuture ─
    @Async("taskExecutor")
    public CompletableFuture<CustomerResponse> findCustomerAsync(Long id) {
        log.info("[{}] Finding customer: {}",
                Thread.currentThread().getName(), id);

        CustomerEntity customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + id));

        return CompletableFuture.completedFuture(toResponse(customer));
    }


    // ── CASO 3: Múltiples tareas paralelas + combinar resultados ──
    @Async("taskExecutor")
    public CompletableFuture<List<OrderEntity>> findOrdersByCustomerAsync(Long customerId) {
        log.info("[{}] Finding orders for customer: {}",
                Thread.currentThread().getName(), customerId);

        List<OrderEntity> orders = orderRepository.findByCustomerCity("New York");
        return CompletableFuture.completedFuture(orders);
    }

    @Async("reportExecutor")
    public CompletableFuture<byte[]> generateCustomerReportAsync(Long customerId) {
        log.info("[{}] Generating report for customer: {}",
                Thread.currentThread().getName(), customerId);

        // Operación lenta — genera PDF, CSV, etc.
        //byte[] report = reportService.generatePdf(customerId);
        //return CompletableFuture.completedFuture(report);
        return null;
    }


    // ── CASO 4: Procesamiento en batch asíncrono ──────────────────
    @Async("taskExecutor")
    public CompletableFuture<Integer> processInactiveCustomersAsync() {
        log.info("[{}] Processing inactive customers...",
                Thread.currentThread().getName());

        List<CustomerEntity> inactive = customerRepository
                .findActiveCustomers(0L);  // clientes sin órdenes aprobadas

        // Procesa en chunks para no saturar memoria
        int processed = 0;
        for (CustomerEntity customer : inactive) {
            try {
                // Lógica de negocio por cada customer
                sendWelcomeEmail(customer); // otra tarea async dentro de async
                processed++;
            } catch (Exception e) {
                log.warn("Failed to process customer: {}", customer.getId(), e);
            }
        }

        log.info("Processed {} inactive customers", processed);
        return CompletableFuture.completedFuture(processed);
    }


    public CustomerResponse toResponse(CustomerEntity customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getCity()
        );
    }

    public CustomerEntity create(@Valid CreateCustomerRequest req) {
        CustomerEntity entity = customerMapper.toEntity(req);
        entity = customerRepository.save(entity);
        return entity;
    }

    public List<CustomerResponse> getCustomers() {
        List<CustomerEntity> customers = customerRepository.findAll();
        return customers.stream()
                .map(this::toResponse)
                .toList();
    }
}
