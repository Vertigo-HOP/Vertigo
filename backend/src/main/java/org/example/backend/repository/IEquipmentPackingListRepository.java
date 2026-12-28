package org.example.backend.repository;

import org.example.backend.model.EquipmentPackingList;
import org.example.backend.model.PackingListStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import java.time.LocalDate;
import java.util.List;

public interface IEquipmentPackingListRepository extends JpaRepository<EquipmentPackingList, Integer> {

    // Finds equipment reservations with overlapping dates and a specific status.
    List<EquipmentPackingList> findByEquipment_EquipmentIdAndPackingList_StatusAndPackingList_StartDateLessThanEqual(
            Integer equipmentId, PackingListStatus status, LocalDate endDate
    );

    boolean existsByEquipment_EquipmentIdAndPackingList_StatusInAndQuantityGreaterThan(Integer equipmentId, List<PackingListStatus> statuses, Integer quantity);

    void deleteAllByEquipment_EquipmentId(Integer equipmentId);
}
