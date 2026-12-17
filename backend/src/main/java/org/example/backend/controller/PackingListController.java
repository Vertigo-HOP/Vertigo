package org.example.backend.controller;

import jakarta.validation.Valid;
import org.example.backend.dto.*;
import org.example.backend.model.PackingList;
import org.example.backend.service.PackingListService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/packinglist")
public class PackingListController {

    private final PackingListService packingListService;

    public PackingListController(PackingListService packingListService) {
        this.packingListService = packingListService;
    }

    @PostMapping("/create")
    public ResponseEntity<PackingListResponseDTO> packingList(@Valid @RequestBody PackingListRequestDTO requestDTO) {
        PackingListResponseDTO responseDTO = packingListService.createPackingList(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PostMapping("/{id}/equipment")
    public ResponseEntity<EquipmentPackingListResponseDTO> addEquipment(@PathVariable Integer id, @Valid @RequestBody EquipmentPackingListRequestDTO requestDTO) {
        EquipmentPackingListResponseDTO responseDTO = packingListService.createEquipment(id, requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<PackingListResponseDTO>> readAllPackingLists() {

        List<PackingListResponseDTO> responseDTO =
                packingListService.readAllPackingLists();

        return ResponseEntity.ok(responseDTO);
    }


    @GetMapping("/{id}")
    public ResponseEntity<PackingListDetailsResponseDTO> readPackingListById(
            @PathVariable Integer id) {
        PackingListDetailsResponseDTO responseDTO =
                packingListService.readPackingListById(id);

        return ResponseEntity.ok(responseDTO);
    }


    @PutMapping("/{id}")
    public ResponseEntity<PackingListDetailsResponseDTO> updatePackingList(
            @PathVariable Integer id,
            @Valid @RequestBody PackingListUpdateRequestDTO requestDTO) {

        PackingListDetailsResponseDTO responseDTO =
                packingListService.updatePackingList(id, requestDTO);

        return ResponseEntity.ok(responseDTO);
    }

}
