package org.example.backend.dto;

import jakarta.validation.Valid;

import java.util.List;

public record ReservedPackingListUpdateRequestDTO(String comment, List<@Valid EquipmentPackingListRequestDTO> equipment) {
}
