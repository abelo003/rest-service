package com.wizeline.core.dto;

import java.math.BigDecimal;

public record ItemDto(Long id, String name, String description, BigDecimal price) {}