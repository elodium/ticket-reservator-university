package org.example.ticketreservator.auth;

public record AuthResponse(
        String token,
        String email,
        String role
) {
}