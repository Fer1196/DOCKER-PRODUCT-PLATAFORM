package com.plataforma.bff.dto;

// Re-export nested records for convenience
public record UserDto(String id, String name, String email, String role) {}
