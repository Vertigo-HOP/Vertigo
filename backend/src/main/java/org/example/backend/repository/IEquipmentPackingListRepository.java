package org.example.backend.repository;

import org.example.backend.model.EquipmentPackingList;
import org.example.backend.model.PackingListStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import java.time.LocalDate;

public interface IEquipmentPackingListRepository extends JpaRepository<EquipmentPackingList, Integer> {

    // Finds equipment reservations with overlapping dates and a specific status.
    List<EquipmentPackingList> findByEquipment_EquipmentIdAndPackingList_StatusInAndPackingList_StartDateLessThanEqualAndPackingList_EndDateGreaterThanEqual(
            Integer equipmentId, List<PackingListStatus> statuses, LocalDate endDate, LocalDate startDate
    );

    boolean existsByEquipment_EquipmentIdAndPackingList_StatusInAndQuantityGreaterThan(Integer equipmentId, List<PackingListStatus> statuses, Integer quantity);

    void deleteAllByEquipment_EquipmentId(Integer equipmentId);
}
