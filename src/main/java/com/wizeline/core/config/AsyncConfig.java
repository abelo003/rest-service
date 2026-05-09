package com.wizeline.core.config;

import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import lombok.extern.slf4j.Slf4j;

// ─────────────────────────────────────────────────────────────────
// PASO 1 — Configurar el ThreadPool para tareas async
// ─────────────────────────────────────────────────────────────────
@Configuration
@EnableAsync  // ← OBLIGATORIO para que @Async funcione
@Slf4j
public class AsyncConfig implements AsyncConfigurer {

    // Pool para tareas de negocio generales
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(5);        // hilos siempre activos
        executor.setMaxPoolSize(20);        // máximo de hilos bajo carga
        executor.setQueueCapacity(100);     // cola si todos los hilos están ocupados
        executor.setThreadNamePrefix("walmart-task-");
        executor.setKeepAliveSeconds(60);   // tiempo antes de destruir hilo idle

        // Qué hacer cuando la cola Y el pool están llenos
        // CallerRunsPolicy: el hilo que llama ejecuta la tarea (backpressure)
        executor.setRejectedExecutionHandler(
                new ThreadPoolExecutor.CallerRunsPolicy()
        );

        // Esperar que las tareas terminen antes de shutdown
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);

        executor.initialize();
        return executor;
    }

    // Pool dedicado para notificaciones — aislado del pool principal
    @Bean(name = "notificationExecutor")
    public Executor notificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("walmart-notification-");
        executor.initialize();
        return executor;
    }

    // Pool para reportes — tareas largas, menos concurrencia
    @Bean(name = "reportExecutor")
    public Executor reportExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("walmart-report-");
        executor.initialize();
        return executor;
    }

    // Manejo global de excepciones en tareas @Async
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (throwable, method, params) -> {
            log.error("Async error in method: {} | params: {} | error: {}",
                    method.getName(), Arrays.toString(params),
                    throwable.getMessage(), throwable);
            // Aquí podrías: enviar alerta, guardar en BD, reintentar
        };
    }
}
