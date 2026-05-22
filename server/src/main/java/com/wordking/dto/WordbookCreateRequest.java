package com.wordking.dto;

import jakarta.validation.constraints.NotBlank;

public record WordbookCreateRequest(
    @NotBlank String name,
    String description
) {}
