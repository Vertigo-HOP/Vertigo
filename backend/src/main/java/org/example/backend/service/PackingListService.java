package org.example.backend.service;

import org.example.backend.dto.*;
import org.example.backend.model.PackingListStatus;
import org.springframework.transaction.annotation.Transactional;
import org.example.backend.model.Equipment;
import org.example.backend.model.EquipmentPackingList;
import org.example.backend.model.PackingList;
import org.example.backend.repository.IEquipmentPackingListRepository;
import org.example.backend.repository.IEquipmentRepository;
import org.example.backend.repository.IPackingListRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class PackingListService {

    private final IPackingListRepository packingListRepository;
    private final IEquipmentRepository equipmentRepository;
    private final IEquipmentPackingListRepository equipmentPackingListRepository;

    public PackingListService(IPackingListRepository packingListRepository, IEquipmentRepository equipmentRepository, IEquipmentPackingListRepository equipmentPackingListRepository) {
        this.packingListRepository = packingListRepository;
        this.equipmentRepository = equipmentRepository;
        this.equipmentPackingListRepository = equipmentPackingListRepository;
    }

    public PackingListResponseDTO createPackingList(PackingListRequestDTO requestDTO) {

        if (requestDTO.endDate().isBefore(requestDTO.startDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "End date cannot be before start date"
            );
        }

        PackingList packingList = new PackingList();

        packingList.setTitle(requestDTO.title());
        packingList.setStartDate(requestDTO.startDate());
        packingList.setEndDate(requestDTO.endDate());
        packingList.setStatus(PackingListStatus.DRAFT);
        packingList.setComment(requestDTO.comment());

        PackingList createdPackingList = packingListRepository.save(packingList);

        return new PackingListResponseDTO(
                createdPackingList.getPackingListId(),
                createdPackingList.getTitle(),
                createdPackingList.getStartDate(),
                createdPackingList.getEndDate(),
                createdPackingList.getStatus(),
                createdPackingList.getComment()
        );
    }

    @Transactional
    public EquipmentPackingListResponseDTO addEquipment(
            Integer packingListId,
            EquipmentPackingListRequestDTO requestDTO) {


        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Packing list not found"));

        // Only allow equipment to be added to draft packing lists
        if (packingList.getStatus() != PackingListStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Equipment can only be added to draft packing lists");
        }

        // Lock equipment to prevent concurrent database operations
        Map<Integer, Equipment> lockedEquipment = lockAndValidateEquipment(List.of(requestDTO), packingList);

        Equipment equipment = lockedEquipment.get(requestDTO.equipmentId());

        // Check if equipment is already added to the packing list
        boolean alreadyAdded = packingList.getEquipmentPackingLists().stream()
                .anyMatch(item -> item.getEquipment().getEquipmentId().equals(equipment.getEquipmentId()));

        if (alreadyAdded) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Equipment is already added to the packing list");
        }

        EquipmentPackingList equipmentPackingList = new EquipmentPackingList();

        equipmentPackingList.setPackingList(packingList);
        equipmentPackingList.setEquipment(equipment);
        equipmentPackingList.setQuantity(requestDTO.quantity());
        equipmentPackingList.setPackedQuantity(0);

        EquipmentPackingList createdEquipmentPackingList = equipmentPackingListRepository.save(equipmentPackingList);

        return new EquipmentPackingListResponseDTO(
                createdEquipmentPackingList.getEquipmentPackingListId(),
                createdEquipmentPackingList.getEquipment().getEquipmentId(),
                createdEquipmentPackingList.getQuantity(),
                createdEquipmentPackingList.getPackedQuantity()
        );
    }

    @Transactional
    public PackingListResponseDTO reservePackingList(Integer packingListId) {
        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Packing list not found"));

        // Ensure packing list is still a draft
        if (packingList.getStatus() != PackingListStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Packing list cannot be reserved");
        }

        List<EquipmentPackingListRequestDTO> equipmentItems =
                packingList.getEquipmentPackingLists().stream()
                        .map(
                                item -> new EquipmentPackingListRequestDTO(
                                        item.getEquipment().getEquipmentId(),
                                        item.getQuantity()))
                        .toList();

        boolean allEquipmentPacked = packingList.getEquipmentPackingLists().stream()
                .allMatch(item -> item.getPackedQuantity().equals(item.getQuantity()));

        if (!allEquipmentPacked) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "All equipment must be fully packed before reservation");
        }

        lockAndValidateEquipment(equipmentItems, packingList);

        // Update the packing list status
        packingList.setStatus(PackingListStatus.RESERVED);

        PackingList reservedPackingList = packingListRepository.save(packingList);

        return new PackingListResponseDTO(
                reservedPackingList.getPackingListId(), reservedPackingList.getTitle(), reservedPackingList.getStartDate(),
                reservedPackingList.getEndDate(), reservedPackingList.getStatus(), reservedPackingList.getComment()
        );
    }

    @Transactional
    public PackingListResponseDTO completePackingList(Integer packingListId) {
        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Packing list not found"));

        if (packingList.getStatus() != PackingListStatus.RESERVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only reserved packing lists can be completed");
        }

        boolean allEquipmentUnpacked = packingList.getEquipmentPackingLists().stream()
                .allMatch(item -> item.getPackedQuantity() == 0);

        if(!allEquipmentUnpacked){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "All equipment must be unpacked before completing the packing list");
        }

        packingList.setStatus(PackingListStatus.COMPLETED);
        PackingList completedPackingList = packingListRepository.save(packingList);

        return new PackingListResponseDTO(completedPackingList.getPackingListId(), completedPackingList.getTitle(),
                completedPackingList.getStartDate(), completedPackingList.getEndDate(), completedPackingList.getStatus(),
                completedPackingList.getComment());
    }

    // Validates equipment availability for a given packing list period.
    private int validateEquipmentAvailability(Equipment equipment, Integer requestedQuantity, PackingList packingList) {

        // Find existing reservations that started before the requested end date
        List<EquipmentPackingList> reservations =
                equipmentPackingListRepository.findByEquipment_EquipmentIdAndPackingList_StatusAndPackingList_StartDateLessThanEqualAndPackingList_EndDateGreaterThanEqual(
                        equipment.getEquipmentId(), PackingListStatus.RESERVED, packingList.getEndDate(), packingList.getStartDate()
                );

        // Calculate the total quantity already reserved
        int reservedUnits = reservations.stream().mapToInt(EquipmentPackingList::getPackedQuantity).sum();

        // Calculate the remaining available equipment
        int availableUnits = equipment.getNumberOfUnits() - equipment.getRepairUnits() - reservedUnits;

        // Ensure enough equipment is available
        if (requestedQuantity != null && requestedQuantity > availableUnits) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough available equipment: " + equipment.getName());
        }

        return availableUnits;
    }

    // Locks equipment and validates availability before making reservations.
    private Map<Integer, Equipment> lockAndValidateEquipment(List<EquipmentPackingListRequestDTO> equipmentItems, PackingList packingList) {
        // sort equipment by id to ensure consistent locking order
        List<EquipmentPackingListRequestDTO> sortedEquipment = equipmentItems.stream()
                .sorted((a, b) -> Integer.compare(
                        a.equipmentId(), b.equipmentId()))
                .toList();

        Map<Integer, Equipment> lockedEquipment = new HashMap<>();

        for (EquipmentPackingListRequestDTO item : sortedEquipment) {
            Equipment equipment = equipmentRepository.findWithLockByEquipmentId(item.equipmentId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found"));

            validateEquipmentAvailability(equipment, item.quantity(), packingList);

            lockedEquipment.put(equipment.getEquipmentId(), equipment);
        }

        return lockedEquipment;
    }

    // Retrieves the available quantity of equipment for a specific packing list.
    public int getAvailableQuantity(Integer packingListId, Integer equipmentId) {
        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Packing list not found"));

        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found"));

        return validateEquipmentAvailability(equipment, null, packingList);
    }

    public List<PackingListResponseDTO> readAllPackingLists() {
        List<PackingList> packingLists = packingListRepository.findAll();

        return packingLists.stream()
                .map(packingList -> new PackingListResponseDTO(
                        packingList.getPackingListId(),
                        packingList.getTitle(),
                        packingList.getStartDate(),
                        packingList.getEndDate(),
                        packingList.getStatus(),
                        packingList.getComment()
                )).toList();
    }

    @Transactional
    public EquipmentPackingListResponseDTO updatePackedQuantity(Integer packingListId, Integer equipmentPackingListId, Integer packedQuantity) {
        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Packing list not found"));

        if (packingList.getStatus() == PackingListStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Completed packing lists cannot be changed");
        }

        EquipmentPackingList item = equipmentPackingListRepository.findById(equipmentPackingListId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found in packing list"));

        if (!item.getPackingList().getPackingListId().equals(packingListId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found in packing list");
        }

        if (packedQuantity < 0 || packedQuantity > item.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Packed quantity must be between 0 and the required quantity");
        }

        //Reserved packing lists can only decrease packed quantity
        if (packingList.getStatus() == PackingListStatus.RESERVED && packedQuantity > item.getPackedQuantity()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Packed quantity can only be decreased for reserved packing lists");
        }

        item.setPackedQuantity(packedQuantity);
        EquipmentPackingList updatedItem = equipmentPackingListRepository.save(item);

        return new EquipmentPackingListResponseDTO(
                updatedItem.getEquipmentPackingListId(),
                updatedItem.getEquipment().getEquipmentId(),
                updatedItem.getQuantity(),
                updatedItem.getPackedQuantity()
        );
    }


    @Transactional(readOnly = true)
    //sørger for, at vi kan hente pakkelistens tilknyttede udstyr, mens databaseforbindelsens transaktion stadig er aktiv.
    public PackingListDetailsResponseDTO readPackingListById(Integer packingListId) {

        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Packing list not found"
                ));

        List<EquipmentPackingListDetailsResponseDTO> equipment = packingList
                .getEquipmentPackingLists()
                .stream()
                .map(item -> new EquipmentPackingListDetailsResponseDTO(
                        item.getEquipmentPackingListId(),
                        item.getEquipment().getEquipmentId(),
                        item.getEquipment().getName(),
                        item.getQuantity(),
                        item.getPackedQuantity()
                )).toList();


        return new PackingListDetailsResponseDTO(
                packingList.getPackingListId(),
                packingList.getTitle(),
                packingList.getStartDate(),
                packingList.getEndDate(),
                packingList.getStatus(),
                packingList.getComment(),
                equipment
        );
    }

    @Transactional
    public PackingListDetailsResponseDTO updatePackingList(
            Integer packingListId,
            PackingListUpdateRequestDTO requestDTO) {

        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Packing list not found"));

        // only allow draft packing lists to be edited
        if (packingList.getStatus() != PackingListStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only draft packing lists can be edited");
        }

        packingList.setTitle(requestDTO.title());
        packingList.setComment(requestDTO.comment());

        if (requestDTO.equipment() != null) {
            Set<Integer> equipmentIds = new HashSet<>();

            for (EquipmentPackingListRequestDTO item : requestDTO.equipment()) {
                if (!equipmentIds.add(item.equipmentId())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate equipment ID");
                }
            }

            // lock equipment and check availability
            Map<Integer, Equipment> lockedEquipment = lockAndValidateEquipment(requestDTO.equipment(), packingList);

            List<EquipmentPackingList> currentEquipment =
                    packingList.getEquipmentPackingLists();

            // remove equipment that is no longer included
            currentEquipment.removeIf(existing -> {
                boolean equipmentStillExists = equipmentIds.contains(existing.getEquipment().getEquipmentId());

                if (!equipmentStillExists) {
                    equipmentPackingListRepository.delete(existing);
                    return true;
                }

                return false;
            });

            // add new equipment or update existing quantities
            for (EquipmentPackingListRequestDTO item : requestDTO.equipment()) {

                Equipment equipment = lockedEquipment.get(item.equipmentId());

                EquipmentPackingList existing = currentEquipment.stream()
                        .filter(e -> e.getEquipment().getEquipmentId().equals(item.equipmentId()))
                        .findFirst().orElse(null);

                if (existing != null) {
                    if (item.quantity() < existing.getPackedQuantity()) {
                        throw new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Quantity cannot be less than packed quantity"
                        );
                    }
                    existing.setQuantity(item.quantity());
                    equipmentPackingListRepository.save(existing);

                } else {

                    EquipmentPackingList newEquipment = new EquipmentPackingList();

                    newEquipment.setPackingList(packingList);
                    newEquipment.setEquipment(equipment);
                    newEquipment.setQuantity(item.quantity());
                    newEquipment.setPackedQuantity(0);

                    equipmentPackingListRepository.save(newEquipment);
                    currentEquipment.add(newEquipment);
                }
            }

        }
        packingListRepository.save(packingList);

        return readPackingListById(packingListId);
    }

    @Transactional
    public void deletePackingList(Integer packingListId){
        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Packing list not found"));

        if (packingList.getStatus() != PackingListStatus.COMPLETED){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only completed packing lists can be deleted");
        }

        //delete associated equipment entries first
        equipmentPackingListRepository.deleteAll(packingList.getEquipmentPackingLists());

        //delete packing list
        packingListRepository.delete(packingList);
    }
}


