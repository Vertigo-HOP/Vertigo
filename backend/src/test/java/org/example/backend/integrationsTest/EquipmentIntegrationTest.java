package org.example.backend.integrationsTest;

import org.example.backend.dto.EquipmentRequestDTO;
import org.example.backend.model.Category;
import org.example.backend.model.Equipment;
import org.example.backend.repository.IEquipmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class EquipmentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IEquipmentRepository equipmentRepository;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void createEquipmentSuccess() throws Exception{
        // arrange
        EquipmentRequestDTO request = new EquipmentRequestDTO(Category.POWER, "Power Cable 20m", 2.0, "Schuko", 10, 0, 10);

        // act
        mockMvc.perform(post("/api/equipment/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Power Cable 20m"))
                .andExpect(jsonPath("$.category").value(Category.POWER.toString()));

        // assert
        List<Equipment> savedEquipments = equipmentRepository.findAll();

        assertEquals(15, savedEquipments.size());

        Equipment createdEquipment = savedEquipments.stream()
                .filter(e -> e.getName().equals("Power Cable 20m"))
                .findFirst()
                .orElseThrow();

        assertEquals(Category.POWER, createdEquipment.getCategory());
        assertEquals(10, createdEquipment.getNumberOfUnits());
        assertEquals("Schuko", createdEquipment.getBrand());
    }


}
