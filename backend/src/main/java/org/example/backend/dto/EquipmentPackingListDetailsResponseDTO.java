package org.example.backend.dto;

public record EquipmentPackingListDetailsResponseDTO(
        Integer id,
        Integer equipment,
        String equipmentName,
        int quantity,
        int packedQuantity
) {
}
