package org.example.dto;

public record StaffRegisterDto(
        String login,
        String password,
        String fullName,
        String role,
        Long pharmacyId
) { }
