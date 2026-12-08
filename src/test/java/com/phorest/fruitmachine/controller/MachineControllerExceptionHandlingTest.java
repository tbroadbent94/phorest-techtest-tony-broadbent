package com.phorest.fruitmachine.controller;

import com.phorest.fruitmachine.exception.ApiExceptionHandler;
import com.phorest.fruitmachine.exception.OutstandingFreePlaysException;
import com.phorest.fruitmachine.service.MachineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MachineControllerExceptionHandlingTest {

    private MachineService machineService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        machineService = mock(MachineService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new MachineController(machineService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void rejectsReconfigurationWithOutstandingFreePlays() throws Exception {
        when(machineService.configure(any())).thenThrow(new OutstandingFreePlaysException(
                "Cannot update machine configuration when there are remaining free plays"));

        mockMvc.perform(put("/api/machine/configuration")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "slotCount": 3,
                                  "colours": ["Black", "White", "Green"],
                                  "minAdjacentMatches": 2,
                                  "playCost": 1.00,
                                  "startFloat": 0.00
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Configuration conflict"))
                .andExpect(jsonPath("$.detail")
                        .value("Cannot update machine configuration when there are remaining free plays"));
    }

    @Test
    void returnsSanitisedResponseForUnexpectedExceptions() throws Exception {
        when(machineService.play()).thenThrow(new IllegalStateException("Sensitive implementation detail"));

        mockMvc.perform(post("/api/machine/play"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Internal server error"))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"))
                .andExpect(content().string(not(containsString("Sensitive implementation detail"))));
    }
}
