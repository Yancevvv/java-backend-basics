package org.example.dto;

public record UserEvent(
        String operation,
        String email,
        String name
) {}
