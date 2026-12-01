package org.example.backend.dto;

import org.example.backend.model.PackingListStatus;

import java.time.LocalDate;
import java.util.List;

public record PackingListDetailsResponseDTO(
        Integer packingListID,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        PackingListStatus status,
        String comment,
        List<EquipmentPackingListDetailsResponseDTO> equipment
)
{

}
