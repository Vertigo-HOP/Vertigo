package org.example.backend.service;

import org.example.backend.dto.*;
import org.example.backend.model.Equipment;
import org.example.backend.model.EquipmentPackingList;
import org.example.backend.model.PackingList;
import org.example.backend.model.PackingListStatus;
import org.example.backend.repository.IEquipmentPackingListRepository;
import org.example.backend.repository.IEquipmentRepository;
import org.example.backend.repository.IPackingListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PackingListServiceTest {

    @Mock
    private IPackingListRepository packingListRepository;

    @Mock
    private IEquipmentRepository equipmentRepository;

    @Mock
    private IEquipmentPackingListRepository equipmentPackingListRepository;

    @InjectMocks
    private PackingListService packingListService;

    private PackingListRequestDTO requestDTO;
    private PackingList packingList;

    @BeforeEach
    void setUp() {

        // ARRANGE
        requestDTO = new PackingListRequestDTO(
                "Roskilde Festival",
                LocalDate.of(2027, 6, 25),
                LocalDate.of(2027, 6, 28),
                PackingListStatus.DRAFT,
                "Test Pakkeliste"
        );
        packingList = new PackingList();
        packingList.setPackingListId(1);
        packingList.setTitle(requestDTO.title());
        packingList.setStartDate(requestDTO.startDate());
        packingList.setEndDate(requestDTO.endDate());
        packingList.setStatus(requestDTO.status());
        packingList.setComment(requestDTO.comment());
        packingList.setEquipmentPackingLists(new ArrayList<>());
    }

    @Test
    void addPackingListSuccess() {

        // ARRANGE
        when(packingListRepository.save(any(PackingList.class)))
                .thenReturn(packingList);

        // ACT
        PackingListResponseDTO result = packingListService.createPackingList(requestDTO);

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.packingListId());
        assertEquals("Roskilde Festival", result.title());
        assertEquals(LocalDate.of(2027, 6, 25), result.startDate());
        assertEquals(LocalDate.of(2027, 6, 28), result.endDate());
        assertEquals(PackingListStatus.DRAFT, result.status());
        assertEquals("Test Pakkeliste", result.comment());

        verify(packingListRepository, times(1)).save(any(PackingList.class));
    }

    @Test
    void addPackingListFail() {

        // ARRANGE
        when(packingListRepository.save(any(PackingList.class)))
                .thenThrow(new RuntimeException("Database Error"));

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> {
            packingListService.createPackingList(requestDTO);
        });

        verify(packingListRepository).save(any(PackingList.class));
    }

    @Test
    void addPackingListFailWhenEndDateIsBeforeStartDate() {

        // ARRANGE
        PackingListRequestDTO invalidRequestDTO = new PackingListRequestDTO(
                "Roskilde Festival",
                LocalDate.of(2027, 6, 28),
                LocalDate.of(2027, 6, 25),
                PackingListStatus.DRAFT,
                "Test pakkeliste"
        );

        // ACT & ASSERT
        assertThrows(ResponseStatusException.class, () ->
                packingListService.createPackingList(invalidRequestDTO));

        verify(packingListRepository, never()).save(any(PackingList.class));
    }


    @Test
    void readAllPackingListsSuccess() {
        // ARRANGE
        when(packingListRepository.findAll()).thenReturn(List.of(packingList));

        // ACT
        List<PackingListResponseDTO> result = packingListService.readAllPackingLists();

        //ASSERT
        assertEquals(1, result.size());

        assertEquals(packingList.getPackingListId(), result.get(0).packingListId());
        assertEquals(packingList.getTitle(), result.get(0).title());
        assertEquals(packingList.getStartDate(), result.get(0).startDate());
        assertEquals(packingList.getEndDate(), result.get(0).endDate());
        assertEquals(packingList.getStatus(), result.get(0).status());
        assertEquals(packingList.getComment(), result.get(0).comment());

        verify(packingListRepository).findAll();

    }


    @Test
    void readAllPackingListsEmpty() {
        //ARRANGE
        when(packingListRepository.findAll()).thenReturn(List.of());

        //ACT
        List<PackingListResponseDTO> result =
                packingListService.readAllPackingLists();

        //ASSERT
        assertEquals(0, result.size());

        verify(packingListRepository, times(1)).findAll();
    }


    @Test
    void readAllPackingListsFail() {
        //ARRANGE
        when(packingListRepository.findAll())
                .thenThrow(new RuntimeException("Error"));

        //ACT & ASSERT
        assertThrows(RuntimeException.class, () -> {
            packingListService.readAllPackingLists();
        });

        verify(packingListRepository, times(1)).findAll();
    }


    @Test
    void readPackingListByIdSuccess() {
        //ARRANGE
        Equipment equipment = new Equipment();
        equipment.setEquipmentId(1);
        equipment.setName("LED Par 64");


        EquipmentPackingList equipmentPackingList = new EquipmentPackingList();
        equipmentPackingList.setEquipmentPackingListId(1);
        equipmentPackingList.setEquipment(equipment);
        equipmentPackingList.setPackingList(packingList);
        equipmentPackingList.setQuantity(10);
        equipmentPackingList.setPackedQuantity(2);

        packingList.setEquipmentPackingLists(List.of(equipmentPackingList));

        when(packingListRepository.findById(1))
                .thenReturn(Optional.of(packingList));

        //ACT
        PackingListDetailsResponseDTO result  = packingListService.readPackingListById(1);


        //ASSERT
        assertEquals(packingList.getPackingListId(), result.packingListID());
        assertEquals(packingList.getTitle(), result.title());
        assertEquals(packingList.getStartDate(), result.startDate());
        assertEquals(packingList.getEndDate(), result.endDate());
        assertEquals(packingList.getStatus(), result.status());
        assertEquals(packingList.getComment(), result.comment());

        assertEquals(1, result.equipment().size());
        assertEquals(equipment.getEquipmentId(), result.equipment().get(0).id());
        assertEquals(equipment.getName(), result.equipment().get(0).equipmentName());
        assertEquals(10, result.equipment().get(0).quantity());
        assertEquals(2, result.equipment().get(0).packedQuantity());
    }


    @Test
    void updatePackingListSuccess() {

        // ARRANGE
        Equipment equipment = new Equipment();
        equipment.setEquipmentId(1);
        equipment.setName("PentaLED");

        EquipmentPackingList existingEquipment = new EquipmentPackingList();
        existingEquipment.setEquipmentPackingListId(1);
        existingEquipment.setPackingList(packingList);
        existingEquipment.setEquipment(equipment);
        existingEquipment.setQuantity(1);
        existingEquipment.setPackedQuantity(0);

        packingList.getEquipmentPackingLists().add(existingEquipment);

        when(packingListRepository.findById(1)).thenReturn(Optional.of(packingList));

        when(equipmentRepository.findById(1)).thenReturn(Optional.of(equipment));

        PackingListUpdateRequestDTO updateRequestDTO =
                new PackingListUpdateRequestDTO(
                        "Refrakto med DSS",
                        List.of(new EquipmentPackingListRequestDTO(1, 5))
                );

        //ACT
        PackingListDetailsResponseDTO result = packingListService.updatePackingList(1, updateRequestDTO);

        //ASSERT
        assertEquals("Refrakto med DSS", result.title());
        assertEquals(5, result.equipment().get(0).quantity());

        verify(packingListRepository).save(packingList);
        verify(equipmentPackingListRepository).save(existingEquipment);

    }

    @Test
    void updatePackingListAddEquipmentSuccess() {

        //ARRANGE
        Equipment equipment1 = new Equipment();
        equipment1.setEquipmentId(1);
        equipment1.setName("PentaLED");

        EquipmentPackingList existingEquipment = new EquipmentPackingList();
        existingEquipment.setEquipmentPackingListId(1);
        existingEquipment.setPackingList(packingList);
        existingEquipment.setEquipment(equipment1);
        existingEquipment.setQuantity(1);
        existingEquipment.setPackedQuantity(0);

        packingList.getEquipmentPackingLists().add(existingEquipment);

        Equipment equipment2 = new Equipment();
        equipment2.setEquipmentId(2);
        equipment2.setName("SplitLED");

        when(packingListRepository.findById(1)).thenReturn(Optional.of(packingList));

        when(equipmentRepository.findById(1)).thenReturn(Optional.of(equipment1));

        when(equipmentRepository.findById(2)).thenReturn(Optional.of(equipment2));

        PackingListUpdateRequestDTO updateRequestDTO = new PackingListUpdateRequestDTO(
                "Roskilde Festival",
                List.of(
                        new EquipmentPackingListRequestDTO(1,1),
                        new EquipmentPackingListRequestDTO(2,3)
                )
        );

        //ACT
        PackingListDetailsResponseDTO result = packingListService.updatePackingList(1, updateRequestDTO);

        //ASSERT
        assertEquals(2, result.equipment().size());
        assertEquals("SplitLED", result.equipment().get(1).equipmentName());
        assertEquals(3, result.equipment().get(1).quantity());

        verify(equipmentPackingListRepository, times(2)).save(any(EquipmentPackingList.class));

    }

    @Test
    void updatePackingListRemoveEquipmentSuccess() {

        //ARRANGE
        Equipment equipment = new Equipment();
        equipment.setEquipmentId(1);
        equipment.setName("PentaLED");

        EquipmentPackingList existingEquipment = new EquipmentPackingList();
        existingEquipment.setEquipmentPackingListId(1);
        existingEquipment.setPackingList(packingList);
        existingEquipment.setEquipment(equipment);
        existingEquipment.setQuantity(1);
        existingEquipment.setPackedQuantity(0);

        packingList.getEquipmentPackingLists().add(existingEquipment);

        when(packingListRepository.findById(1)).thenReturn(Optional.of(packingList));

        PackingListUpdateRequestDTO updateRequestDTO = new PackingListUpdateRequestDTO(
                "Roskilde Festival",
                List.of()
        );

        //ACT
        PackingListDetailsResponseDTO result = packingListService.updatePackingList(1, updateRequestDTO);


        //ASSERT
        assertTrue(result.equipment().isEmpty());

        verify(equipmentPackingListRepository).delete(existingEquipment);

    }



    @Test
    void updatePackingListDuplicateEquipmentIdFail() {
        //ARRANGE
        PackingListUpdateRequestDTO updateRequestDTO =
                new PackingListUpdateRequestDTO(
                        "Roskilde festival",
                        List.of(
                                new EquipmentPackingListRequestDTO(1, 2),
                                new EquipmentPackingListRequestDTO(1, 5)
                        )
                );

        when(packingListRepository.findById(1)).thenReturn(Optional.of(packingList));

        //ACT & ASSERT
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> packingListService.updatePackingList(1, updateRequestDTO)
        );

        assertEquals(400, exception.getStatusCode().value());

        verify(packingListRepository, never()).save(any());
        verify(equipmentPackingListRepository, never()).save(any());
    }




}