package com.phorest.fruitmachine.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MachineControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getsMachineWithDefaultResponseStructure() throws Exception {
        mockMvc.perform(get("/api/machine"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configuration.slotCount").value(4))
                .andExpect(jsonPath("$.configuration.colours").isArray())
                .andExpect(jsonPath("$.configuration.minAdjacentMatches").value(2))
                .andExpect(jsonPath("$.configuration.playCost").value(1.00))
                .andExpect(jsonPath("$.currentFloat").value(100.00))
                .andExpect(jsonPath("$.remainingFreePlays").value(0));
    }

    @Test
    void playsMachineAndReturnsSpinResponseStructure() throws Exception {
        mockMvc.perform(post("/api/machine/play"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slots").isArray())
                .andExpect(jsonPath("$.slots.length()").value(4))
                .andExpect(jsonPath("$.outcome").isString())
                .andExpect(jsonPath("$.freePlayUsed").isBoolean())
                .andExpect(jsonPath("$.amountCharged").isNumber())
                .andExpect(jsonPath("$.prizeAmount").isNumber())
                .andExpect(jsonPath("$.cashPayout").isNumber())
                .andExpect(jsonPath("$.freePlaysCredited").isNumber())
                .andExpect(jsonPath("$.remainingFreePlays").isNumber())
                .andExpect(jsonPath("$.remainingFloat").isNumber());
    }

    @Test
    void configuresMachineWithValidRequest() throws Exception {
        mockMvc.perform(put("/api/machine/configuration")
                        .contentType("application/json")
                        .content("""
                                {
                                  "slotCount": 3,
                                  "colours": ["Black", "White", "Green"],
                                  "minAdjacentMatches": 2,
                                  "playCost": 0.50,
                                  "startFloat": 25.00
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configuration.slotCount").value(3))
                .andExpect(jsonPath("$.configuration.playCost").value(0.50))
                .andExpect(jsonPath("$.currentFloat").value(25.00))
                .andExpect(jsonPath("$.remainingFreePlays").value(0));
    }

    @Test
    void rejectsInvalidRequestFieldsWithValidationDetails() throws Exception {
        mockMvc.perform(put("/api/machine/configuration")
                        .contentType("application/json")
                        .content("""
                                {
                                  "slotCount": 2,
                                  "colours": ["Black", "White", "Green"],
                                  "minAdjacentMatches": 2,
                                  "playCost": 1.00,
                                  "startFloat": 0.00
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid request"))
                .andExpect(jsonPath("$.errors.slotCount[0]")
                        .value("Slot count must be at least three"));
    }

    @Test
    void rejectsInvalidDomainConfiguration() throws Exception {
        mockMvc.perform(put("/api/machine/configuration")
                        .contentType("application/json")
                        .content("""
                                {
                                  "slotCount": 3,
                                  "colours": ["Black", "black", "Green"],
                                  "minAdjacentMatches": 2,
                                  "playCost": 1.00,
                                  "startFloat": 0.00
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid machine configuration"))
                .andExpect(jsonPath("$.detail").value("Colours must be unique"));
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mockMvc.perform(put("/api/machine/configuration")
                        .contentType("application/json")
                        .content("{\"slotCount\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed request"))
                .andExpect(jsonPath("$.detail").value("Request content is malformed or unreadable"));
    }

    @Test
    void preservesNotFoundAndMethodNotAllowedStatuses() throws Exception {
        mockMvc.perform(get("/api/unknown"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/machine"))
                .andExpect(status().isMethodNotAllowed());
    }
}
