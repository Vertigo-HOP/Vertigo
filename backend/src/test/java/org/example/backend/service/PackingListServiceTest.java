package org.example.backend.service;

import org.example.backend.dto.PackingListDetailsResponseDTO;
import org.example.backend.dto.PackingListRequestDTO;
import org.example.backend.dto.PackingListResponseDTO;
import org.example.backend.model.Equipment;
import org.example.backend.model.EquipmentPackingList;
import org.example.backend.model.PackingList;
import org.example.backend.model.PackingListStatus;
import org.example.backend.repository.IPackingListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PackingListServiceTest {

    @Mock
    private IPackingListRepository packingListRepository;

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

}