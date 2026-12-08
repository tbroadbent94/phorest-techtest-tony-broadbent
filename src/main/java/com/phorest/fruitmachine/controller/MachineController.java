package com.phorest.fruitmachine.controller;

import com.phorest.fruitmachine.dto.MachineConfigurationRequest;
import com.phorest.fruitmachine.dto.MachineResponse;
import com.phorest.fruitmachine.dto.SpinResponse;
import com.phorest.fruitmachine.service.MachineService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/machine")
public class MachineController {

    private final MachineService machineService;

    public MachineController(MachineService machineService) {
        this.machineService = machineService;
    }

    @PostMapping("/play")
    public SpinResponse play() {
        return machineService.play();
    }

    @GetMapping
    public MachineResponse getMachine() {
        return machineService.getMachine();
    }

    @PutMapping("/configuration")
    public MachineResponse configure(@Valid @RequestBody MachineConfigurationRequest request) {
        return machineService.configure(request);
    }
}
