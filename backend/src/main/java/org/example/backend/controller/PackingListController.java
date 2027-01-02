package org.example.backend.controller;

import jakarta.validation.Valid;
import org.example.backend.dto.*;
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
    public ResponseEntity<PackingListResponseDTO> createPackingList(@Valid @RequestBody PackingListRequestDTO requestDTO) {
        PackingListResponseDTO responseDTO = packingListService.createPackingList(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PostMapping("/{packingListId}/equipment")
    public ResponseEntity<EquipmentPackingListResponseDTO> addEquipment(@PathVariable Integer packingListId, @Valid @RequestBody EquipmentPackingListRequestDTO requestDTO) {
        EquipmentPackingListResponseDTO responseDTO = packingListService.addEquipment(packingListId, requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PutMapping("/{packingListId}/reserve")
    public ResponseEntity<PackingListResponseDTO> reservePackingList(@PathVariable Integer packingListId){
        PackingListResponseDTO responseDTO = packingListService.reservePackingList(packingListId);

        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/{packingListId}/complete")
    public ResponseEntity<PackingListResponseDTO> completePackingList(@PathVariable Integer packingListId){
        PackingListResponseDTO responseDTO = packingListService.completePackingList(packingListId);

        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/{packingListId}/equipment/{equipmentId}/availability")
    public ResponseEntity<Integer> getAvailableQuantity(@PathVariable Integer packingListId, @PathVariable Integer equipmentId){
        int availabilityQuantity = packingListService.getAvailableQuantity(packingListId, equipmentId);

        return ResponseEntity.ok(availabilityQuantity);
    }

    @PutMapping("/{packingListId}/equipment/{equipmentPackingListId}/packed")
    public ResponseEntity<EquipmentPackingListResponseDTO> updatePackedQuantity(@PathVariable Integer packingListId,
                                                                                @PathVariable Integer equipmentPackingListId,
                                                                                @RequestParam Integer packedQuantity){
        EquipmentPackingListResponseDTO responseDTO = packingListService.updatePackedQuantity(packingListId, equipmentPackingListId, packedQuantity);

        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/{packingListId}/equipment/{equipmentPackingListId}/quantity")
    public ResponseEntity<EquipmentPackingListResponseDTO> updateQuantity(@PathVariable Integer packingListId, @PathVariable Integer equipmentPackingListId,
                                                                          @RequestParam Integer quantity){
        EquipmentPackingListResponseDTO responseDTO = packingListService.updateQuantity(packingListId, equipmentPackingListId, quantity);

        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<PackingListResponseDTO>> readAllPackingLists() {

        List<PackingListResponseDTO> responseDTO =
                packingListService.readAllPackingLists();

        return ResponseEntity.ok(responseDTO);
    }


    @GetMapping("/{packingListID}")
    public ResponseEntity<PackingListDetailsResponseDTO> readPackingListById(
            @PathVariable Integer packingListID) {
        PackingListDetailsResponseDTO responseDTO =
                packingListService.readPackingListById(packingListID);

        return ResponseEntity.ok(responseDTO);
    }


    @PutMapping("/update/{packingListId}")
    public ResponseEntity<PackingListDetailsResponseDTO> updatePackingList(
            @PathVariable Integer packingListId,
            @Valid @RequestBody PackingListUpdateRequestDTO requestDTO) {

        PackingListDetailsResponseDTO responseDTO =
                packingListService.updatePackingList(packingListId, requestDTO);

        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/update/{packingListId}/reserved")
    public ResponseEntity<PackingListDetailsResponseDTO> updateReservedPackingList(@PathVariable Integer packingListId,
                                                                                   @Valid @RequestBody ReservedPackingListUpdateRequestDTO requestDTO){
        PackingListDetailsResponseDTO responseDTO = packingListService.updateReservedPackingList(packingListId, requestDTO);

        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/delete/{packingListId}")
    public ResponseEntity<String> deletePackingList(@PathVariable Integer packingListId){
        packingListService.deletePackingList(packingListId);

        return ResponseEntity.ok("Packing list deleted successfully");
    }

}
