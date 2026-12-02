package com.team15.carbon.controller.api;

import com.team15.carbon.dto.BusinessUnitDto;
import com.team15.carbon.dto.BusinessUnitRequest;
import com.team15.carbon.dto.OrganizationDto;
import com.team15.carbon.dto.OrganizationRequest;
import com.team15.carbon.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for Organization and Business Unit CRUD operations.
 */
@RestController
@RequestMapping("/api")
public class OrganizationRestController {

    private final OrganizationService organizationService;

    public OrganizationRestController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping("/organizations")
    public List<OrganizationDto> getAllOrganizations() {
        return organizationService.getAllOrganizations();
    }

    @GetMapping("/organizations/{id}")
    public OrganizationDto getOrganizationById(@PathVariable Long id) {
        return organizationService.getOrganizationById(id);
    }

    @PostMapping("/organizations")
    public ResponseEntity<OrganizationDto> createOrganization(@Valid @RequestBody OrganizationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(organizationService.createOrganization(request));
    }

    @PutMapping("/organizations/{id}")
    public OrganizationDto updateOrganization(
            @PathVariable Long id,
            @Valid @RequestBody OrganizationRequest request) {
        return organizationService.updateOrganization(id, request);
    }

    @DeleteMapping("/organizations/{id}")
    public ResponseEntity<Void> deleteOrganization(@PathVariable Long id) {
        organizationService.deleteOrganization(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/business-units")
    public List<BusinessUnitDto> getAllBusinessUnits() {
        return organizationService.getAllBusinessUnits();
    }

    @GetMapping("/business-units/{id}")
    public BusinessUnitDto getBusinessUnitById(@PathVariable Long id) {
        return organizationService.getBusinessUnitById(id);
    }

    @PostMapping("/business-units")
    public ResponseEntity<BusinessUnitDto> createBusinessUnit(@Valid @RequestBody BusinessUnitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(organizationService.createBusinessUnit(request));
    }

    @PutMapping("/business-units/{id}")
    public BusinessUnitDto updateBusinessUnit(
            @PathVariable Long id,
            @Valid @RequestBody BusinessUnitRequest request) {
        return organizationService.updateBusinessUnit(id, request);
    }

    @DeleteMapping("/business-units/{id}")
    public ResponseEntity<Void> deleteBusinessUnit(@PathVariable Long id) {
        organizationService.deleteBusinessUnit(id);
        return ResponseEntity.noContent().build();
    }
}
