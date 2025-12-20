package org.example.dto;

public record UserResponseDto(
        Long id,
        String login,
        String fullName,
        String role,
        Long pharmacyId
) {}
