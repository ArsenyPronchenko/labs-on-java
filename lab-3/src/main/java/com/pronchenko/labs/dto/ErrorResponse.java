package com.pronchenko.labs.dto;

public record ErrorResponse(
        String code,
        String message
) {
}

