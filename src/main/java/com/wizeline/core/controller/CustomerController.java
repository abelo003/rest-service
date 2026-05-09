package com.wizeline.core.controller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.wizeline.core.dto.CreateCustomerRequest;
import com.wizeline.core.dto.CustomerResponse;
import com.wizeline.core.dto.DashboardResponse;
import com.wizeline.core.entity.CustomerEntity;
import com.wizeline.core.entity.OrderEntity;
import com.wizeline.core.service.CustomerService;
import com.wizeline.core.service.OrderService;

import jakarta.validation.Valid;

// ─────────────────────────────────────────────────────────────────
// PASO 3 — Controller que combina JPA + Async
// ─────────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerService customerService;
    private final OrderService orderService;

    // Endpoint normal — síncrono
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@RequestBody @Valid CreateCustomerRequest req) {
        CustomerEntity customer = customerService.create(req);

        // Fire and forget — no esperamos que el email termine
        // El response HTTP se devuelve inmediatamente
        customerService.sendWelcomeEmail(customer); // async, no bloquea

        return customerService.toResponse(customer);
    }

    @GetMapping
    public  List<CustomerResponse> findAll() {
        return customerService.getCustomers();
    }


    // Endpoint que combina múltiples operaciones async en paralelo
    @GetMapping("/{id}/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(
            @PathVariable Long id) throws ExecutionException, InterruptedException {

        log.info("Building dashboard for customer: {}", id);
        long start = System.currentTimeMillis();

        // Lanza las 3 operaciones EN PARALELO
        // Sin async: 300ms + 500ms + 400ms = 1200ms
        // Con async: max(300ms, 500ms, 400ms) = 500ms
        CompletableFuture<CustomerResponse> customerFuture =
                customerService.findCustomerAsync(id);

        CompletableFuture<List<OrderEntity>> ordersFuture =
                customerService.findOrdersByCustomerAsync(id);

        CompletableFuture<byte[]> reportFuture =
                customerService.generateCustomerReportAsync(id);

        // Espera que TODAS terminen
        CompletableFuture.allOf(customerFuture, ordersFuture, reportFuture)
                .join();

        // Combina resultados
        DashboardResponse dashboard = DashboardResponse.builder()
                .customer(customerFuture.get())
                .orders(ordersFuture.get())
                .reportSize(reportFuture.get().length)
                .build();

        log.info("Dashboard built in {}ms", System.currentTimeMillis() - start);
        return ResponseEntity.ok(dashboard);
    }


    // Endpoint que devuelve respuesta inmediata y procesa en background
    @PostMapping("/batch/process")
    public ResponseEntity<Map<String, String>> triggerBatchProcess() {

        // Lanza el proceso en background y responde inmediatamente
        CompletableFuture<Integer> future =
                customerService.processInactiveCustomersAsync();

        // Opcionalmente: cuando termine, loguea el resultado
        future.thenAccept(count ->
                log.info("Batch process completed. Processed: {} customers", count)
        ).exceptionally(ex -> {
            log.error("Batch process failed", ex);
            return null;
        });

        // Responde al cliente inmediatamente sin esperar el batch
        return ResponseEntity.accepted().body(
                Map.of("message", "Batch process started",
                        "status", "PROCESSING")
        );
    }
}
