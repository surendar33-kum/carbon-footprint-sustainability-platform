package com.team15.carbon.controller.api;

import com.team15.carbon.dto.EmissionActivityDto;
import com.team15.carbon.dto.EnergyConsumptionRequest;
import com.team15.carbon.dto.TransportOperationalRequest;
import com.team15.carbon.model.EmissionCategory;
import com.team15.carbon.service.EmissionActivityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for logging and querying electricity, fuel, transport, and operational emission activities.
 */
@RestController
@RequestMapping("/api/activities")
public class EmissionActivityRestController {

    private final EmissionActivityService activityService;

    public EmissionActivityRestController(EmissionActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public List<EmissionActivityDto> getActivities(
            @RequestParam(required = false) Long businessUnitId,
            @RequestParam(required = false) EmissionCategory category,
            @RequestParam(defaultValue = "false") boolean highEmissionOnly) {
        if (businessUnitId == null && category == null && !highEmissionOnly) {
            return activityService.getAllActivities();
        }
        return activityService.getFilteredActivities(businessUnitId, category, highEmissionOnly);
    }

    @GetMapping("/recent")
    public List<EmissionActivityDto> getRecentActivities() {
        return activityService.getRecentActivities();
    }

    @GetMapping("/high-emission")
    public List<EmissionActivityDto> getHighEmissionActivities() {
        return activityService.getHighEmissionActivities();
    }

    @PostMapping("/energy")
    public ResponseEntity<EmissionActivityDto> logEnergyActivity(
            @Valid @RequestBody EnergyConsumptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(activityService.logEnergyActivity(request));
    }

    @PostMapping("/transport")
    public ResponseEntity<EmissionActivityDto> logTransportOrOperationalActivity(
            @Valid @RequestBody TransportOperationalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(activityService.logTransportOrOperationalActivity(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return ResponseEntity.noContent().build();
    }
}
