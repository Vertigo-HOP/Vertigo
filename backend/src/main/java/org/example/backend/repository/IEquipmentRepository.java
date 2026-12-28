package org.example.backend.repository;


import jakarta.persistence.LockModeType;
import org.example.backend.model.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface IEquipmentRepository extends JpaRepository<Equipment, Integer> {

    // Retrieves equipment with a pessimistic write lock to prevent concurrent reservations.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Equipment> findWithLockByEquipmentId(Integer equipmentId);

}
