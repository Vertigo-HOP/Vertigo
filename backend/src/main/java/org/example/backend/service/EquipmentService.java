package org.example.backend.service;

import org.apache.coyote.Response;
import org.example.backend.dto.EquipmentRequestDTO;
import org.example.backend.dto.EquipmentResponseDTO;
import org.example.backend.exception.ResourceNotFoundException;
import org.example.backend.model.Category;
import org.example.backend.model.Equipment;
import org.example.backend.model.PackingListStatus;
import org.example.backend.repository.IEquipmentPackingListRepository;
import org.example.backend.repository.IEquipmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EquipmentService {

    private final IEquipmentRepository equipmentRepository;
    private final IEquipmentPackingListRepository equipmentPackingListRepository;

    public EquipmentService(IEquipmentRepository equipmentRepository, IEquipmentPackingListRepository equipmentPackingListRepository) {
        this.equipmentRepository = equipmentRepository;
        this.equipmentPackingListRepository = equipmentPackingListRepository;
    }

    public EquipmentResponseDTO createEquipment(EquipmentRequestDTO request){
        Equipment equipment = new Equipment();

        equipment.setCategory(request.category());
        equipment.setBrand(request.brand());
        equipment.setName(request.name());
        equipment.setWeight(request.weight());
        equipment.setNumberOfUnits(request.numberOfUnits());
        equipment.setRepairUnits(request.repairUnits());
        equipment.setComment(request.comment());

        Equipment createdEquipment = equipmentRepository.save(equipment);

        return new EquipmentResponseDTO(createdEquipment.getEquipmentId(), createdEquipment.getCategory(),
                createdEquipment.getName(), createdEquipment.getWeight(), createdEquipment.getBrand(),
                createdEquipment.getNumberOfUnits(), createdEquipment.getRepairUnits(), createdEquipment.getComment());

    }

    public EquipmentResponseDTO readEquipmentById (Integer equipmentId){
        Equipment equipment= equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with id: " + equipmentId));

        return new EquipmentResponseDTO(equipment.getEquipmentId(), equipment.getCategory(),
                equipment.getName(), equipment.getWeight(), equipment.getBrand(), equipment.getNumberOfUnits(),
                equipment.getRepairUnits(), equipment.getComment());
    }

    public List<EquipmentResponseDTO> readAllEquipments (){
        List<Equipment> equipments = equipmentRepository.findAll();

        return equipments.stream()
                .map(equipment -> new EquipmentResponseDTO(
                        equipment.getEquipmentId(), equipment.getCategory(), equipment.getName(),
                        equipment.getWeight(), equipment.getBrand(), equipment.getNumberOfUnits(),
                        equipment.getRepairUnits(), equipment.getComment()
                ))
                .toList();
    }

    public List<Category> readAllCategories(){
        return List.of(Category.values());
    }

    public EquipmentResponseDTO updateEquipment(Integer equipmentId, EquipmentRequestDTO requestDTO){
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with id: " + equipmentId));

        equipment.setCategory(requestDTO.category());
        equipment.setName(requestDTO.name());
        equipment.setWeight(requestDTO.weight());
        equipment.setRepairUnits(requestDTO.repairUnits());
        equipment.setNumberOfUnits(requestDTO.numberOfUnits());
        equipment.setBrand(requestDTO.brand());
        equipment.setComment(requestDTO.comment());

        equipmentRepository.save(equipment);

         return new EquipmentResponseDTO(
                equipment.getEquipmentId(),
                equipment.getCategory(),
                equipment.getName(),
                equipment.getWeight(),
                equipment.getBrand(),
                equipment.getNumberOfUnits(),
                equipment.getRepairUnits(),
                equipment.getComment()
        );

    }

    @Transactional
    public void deleteEquipment (Integer equipmentId){
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found with id: " + equipmentId));

        boolean isAttachedToActivePackingList = equipmentPackingListRepository
                .existsByEquipment_EquipmentIdAndPackingList_StatusInAndQuantityGreaterThan(equipmentId, List.of(PackingListStatus.DRAFT, PackingListStatus.RESERVED), 0);

        if(isAttachedToActivePackingList){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Equipment cannot be deleted because it is attached to an active packing list.");
        }

        equipmentPackingListRepository.deleteAllByEquipment_EquipmentId(equipmentId);
        equipmentRepository.delete(equipment);
    }


}
