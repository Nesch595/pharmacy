package org.example.dto;

public record UserDto(
        Long id,
        String login,
        String password,
        String fullName,
        String role,
        Long pharmacyId
) {}
