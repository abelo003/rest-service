package com.wizeline.core.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderDto(Long id, String userEmail, BigDecimal total, LocalDateTime createdAt) {}
