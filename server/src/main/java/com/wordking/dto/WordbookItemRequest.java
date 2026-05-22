package com.wordking.dto;

import jakarta.validation.constraints.NotBlank;

public record WordbookItemRequest(
    @NotBlank String itemType,
    @NotBlank Long itemId
) {}
