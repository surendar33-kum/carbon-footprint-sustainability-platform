package com.team15.carbon.controller.api;

import com.team15.carbon.dto.EmissionFactorDto;
import com.team15.carbon.dto.EmissionFactorUpdateRequest;
import com.team15.carbon.service.EmissionFactorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for viewing and updating configurable emission factors and alert thresholds.
 */
@RestController
@RequestMapping("/api/emission-factors")
public class EmissionFactorRestController {

    private final EmissionFactorService emissionFactorService;

    public EmissionFactorRestController(EmissionFactorService emissionFactorService) {
        this.emissionFactorService = emissionFactorService;
    }

    @GetMapping
    public List<EmissionFactorDto> getAllFactors() {
        return emissionFactorService.getAllFactors();
    }

    @PutMapping("/{id}")
    public EmissionFactorDto updateFactor(
            @PathVariable Long id,
            @Valid @RequestBody EmissionFactorUpdateRequest request) {
        return emissionFactorService.updateFactor(id, request);
    }
}
