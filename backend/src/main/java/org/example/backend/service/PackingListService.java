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

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        packingList.setStatus(requestDTO.status());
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

    public EquipmentPackingListResponseDTO addEquipment(
            Integer packingListId,
            EquipmentPackingListRequestDTO requestDTO) {


        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Packing list not found"));

        Equipment equipment = equipmentRepository.findById(requestDTO.equipmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Equipment not found"));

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
    public PackingListResponseDTO reservePackingList(Integer packingListId){
        PackingList packingList = packingListRepository.findById(packingListId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Packing list not found"));

        // Ensure packing list is still a draft
        if (packingList.getStatus() != PackingListStatus.DRAFT){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Packing list cannot be reserved");
        }

        // Sort equipment by ID to ensure a consistent locking order
        List<EquipmentPackingList> equipmentItems = packingList.getEquipmentPackingLists().stream()
                .sorted((a,b) -> Integer.compare(
                        a.getEquipment().getEquipmentId(),
                        b.getEquipment().getEquipmentId()))
                .toList();

        for (EquipmentPackingList item : equipmentItems){
            Integer equipmentId = item.getEquipment().getEquipmentId();

            // Lock equipment to prevent concurrent reservations
            Equipment equipment = equipmentRepository
                    .findWithLockByEquipmentId(equipmentId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found"));

            // Find existing reservations that started before the requested end date
            List<EquipmentPackingList> reservations =
                    equipmentPackingListRepository.findByEquipment_EquipmentIdAndPackingList_StatusAndPackingList_StartDateLessThanEqual(
                            equipmentId, PackingListStatus.RESERVED, packingList.getEndDate());

            // Calculate the total quantity already reserved
            int reservedUnits = reservations.stream().mapToInt(EquipmentPackingList::getQuantity).sum();

            // Calculate the remaining available equipment
            int availableUnits = equipment.getNumberOfUnits() - equipment.getRepairUnits() - reservedUnits;

            // Ensure enough equipment is available
            if (item.getQuantity() > availableUnits){
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough available equipment: " + equipment.getName());
            }
        }

        // Update the packing list status
        packingList.setStatus(PackingListStatus.RESERVED);

        PackingList reservedPackingList = packingListRepository.save(packingList);

        return new PackingListResponseDTO(
                reservedPackingList.getPackingListId(), reservedPackingList.getTitle(), reservedPackingList.getStartDate(),
                reservedPackingList.getEndDate(), reservedPackingList.getStatus(), reservedPackingList.getComment()
        );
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

        Set<Integer> equipmentIds = new HashSet<>();

        for (EquipmentPackingListRequestDTO item : requestDTO.equipment()) {
            if (!equipmentIds.add(item.equipmentId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Duplicate equipment ID");
            }

        }


        packingList.setTitle(requestDTO.title());

        List<EquipmentPackingList> currentEquipment =
                packingList.getEquipmentPackingLists();

        currentEquipment.removeIf(existing -> {
            boolean equipmentStillExists = requestDTO.equipment().stream().anyMatch(item -> item.equipmentId()
                    .equals(existing.getEquipment().getEquipmentId()));

            if (!equipmentStillExists) {
                equipmentPackingListRepository.delete(existing);
                return true;
            }

            return false;
        });

        for (EquipmentPackingListRequestDTO item : requestDTO.equipment()) {

            Equipment equipment = equipmentRepository.findById(item.equipmentId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Equipment not Found"
                    ));

            EquipmentPackingList existing = currentEquipment.stream()
                    .filter(e -> e.getEquipment().getEquipmentId().equals(item.equipmentId()))
                    .findFirst().orElse(null);

            if (existing != null) {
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

        packingListRepository.save(packingList);

        return readPackingListById(packingListId);
    }

}


