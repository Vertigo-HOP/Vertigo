package org.example.backend.controller;

import jakarta.validation.Valid;
import org.example.backend.dto.EquipmentRequestDTO;
import org.example.backend.dto.EquipmentResponseDTO;
import org.example.backend.model.Category;
import org.example.backend.service.EquipmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @PostMapping("/create")
    public ResponseEntity<EquipmentResponseDTO> createEquipment(@Valid @RequestBody EquipmentRequestDTO request){
        EquipmentResponseDTO response = equipmentService.createEquipment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @GetMapping("/{equipmentId}")
    public ResponseEntity<EquipmentResponseDTO> readEquipmentById (@PathVariable Integer equipmentId){
        EquipmentResponseDTO response = equipmentService.readEquipmentById(equipmentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/equipments")
    public ResponseEntity<List<EquipmentResponseDTO>> readAllEquipments(){
        List<EquipmentResponseDTO> reponse = equipmentService.readAllEquipments();

        return ResponseEntity.ok(reponse);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> readAllCategories(){
        List<Category> response = equipmentService.readAllCategories();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/update/{equipmentId}")
    public ResponseEntity<EquipmentResponseDTO> updateEquipment (@Valid @PathVariable Integer equipmentId, @RequestBody EquipmentRequestDTO request){
        EquipmentResponseDTO response = equipmentService.updateEquipment(equipmentId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/{equipmentId}")
    public ResponseEntity<String> deleteEquipment (@PathVariable Integer equipmentId){
        equipmentService.deleteEquipment(equipmentId);
        return ResponseEntity.ok("Equipment deleted successfully");
    }

}
