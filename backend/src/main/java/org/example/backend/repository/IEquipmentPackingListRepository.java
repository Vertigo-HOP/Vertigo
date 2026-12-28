package org.example.backend.repository;

import org.example.backend.model.EquipmentPackingList;
import org.example.backend.model.PackingListStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IEquipmentPackingListRepository extends JpaRepository<EquipmentPackingList, Integer> {

    boolean existsByEquipment_EquipmentIdAndPackingList_StatusInAndQuantityGreaterThan(Integer equipmentId, List<PackingListStatus> statuses, Integer quantity);

    void deleteAllByEquipment_EquipmentId(Integer equipmentId);
}
