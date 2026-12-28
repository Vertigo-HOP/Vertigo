package org.example.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PackingListUpdateRequestDTO(
        @NotBlank
        String title,

        String comment,

        @NotNull
        List<@Valid EquipmentPackingListRequestDTO> equipment
) {

}
