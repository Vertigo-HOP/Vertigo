package org.example.backend.dto;

import org.example.backend.model.Role;

public record LoginResponseDTO(Role role, String name, String token) {
}
