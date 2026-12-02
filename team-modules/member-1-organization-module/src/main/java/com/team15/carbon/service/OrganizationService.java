package com.team15.carbon.service;

import com.team15.carbon.dto.BusinessUnitDto;
import com.team15.carbon.dto.BusinessUnitRequest;
import com.team15.carbon.dto.OrganizationDto;
import com.team15.carbon.dto.OrganizationRequest;
import com.team15.carbon.exception.BusinessValidationException;
import com.team15.carbon.exception.ResourceNotFoundException;
import com.team15.carbon.model.BusinessUnit;
import com.team15.carbon.model.Organization;
import com.team15.carbon.repository.BusinessUnitRepository;
import com.team15.carbon.repository.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service managing CRUD operations for Organizations and their Business Units.
 */
@Service
@Transactional
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final BusinessUnitRepository businessUnitRepository;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            BusinessUnitRepository businessUnitRepository) {
        this.organizationRepository = organizationRepository;
        this.businessUnitRepository = businessUnitRepository;
    }

    @Transactional(readOnly = true)
    public List<OrganizationDto> getAllOrganizations() {
        return organizationRepository.findAll().stream()
                .map(this::toOrganizationDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizationDto getOrganizationById(Long id) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
        return toOrganizationDto(org);
    }

    public OrganizationDto createOrganization(OrganizationRequest request) {
        String trimmedName = request.getName().trim();
        if (organizationRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new BusinessValidationException("An organization with name '" + trimmedName + "' already exists.");
        }
        Organization org = new Organization(trimmedName, request.getIndustry().trim(), request.getHeadquarters().trim());
        return toOrganizationDto(organizationRepository.save(org));
    }

    public OrganizationDto updateOrganization(Long id, OrganizationRequest request) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
        String trimmedName = request.getName().trim();
        organizationRepository.findByNameIgnoreCase(trimmedName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessValidationException("An organization with name '" + trimmedName + "' already exists.");
                });

        org.setName(trimmedName);
        org.setIndustry(request.getIndustry().trim());
        org.setHeadquarters(request.getHeadquarters().trim());
        return toOrganizationDto(organizationRepository.save(org));
    }

    public void deleteOrganization(Long id) {
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
        organizationRepository.delete(org);
    }

    @Transactional(readOnly = true)
    public List<BusinessUnitDto> getAllBusinessUnits() {
        return businessUnitRepository.findAllByOrderByNameAsc().stream()
                .map(this::toBusinessUnitDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public BusinessUnitDto getBusinessUnitById(Long id) {
        BusinessUnit unit = businessUnitRepository.findWithOrganizationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business unit not found with id: " + id));
        return toBusinessUnitDto(unit);
    }

    public BusinessUnitDto createBusinessUnit(BusinessUnitRequest request) {
        Organization org = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + request.getOrganizationId()));
        String normalizedCode = request.getCode().trim().toUpperCase();
        if (businessUnitRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new BusinessValidationException("Business unit code '" + normalizedCode + "' is already in use.");
        }

        BusinessUnit unit = new BusinessUnit(
                request.getName().trim(),
                normalizedCode,
                request.getManagerName().trim(),
                request.getMonthlyBudgetKgCo2(),
                org);
        return toBusinessUnitDto(businessUnitRepository.save(unit));
    }

    public BusinessUnitDto updateBusinessUnit(Long id, BusinessUnitRequest request) {
        BusinessUnit unit = businessUnitRepository.findWithOrganizationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business unit not found with id: " + id));
        Organization org = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + request.getOrganizationId()));

        String normalizedCode = request.getCode().trim().toUpperCase();
        if (!unit.getCode().equalsIgnoreCase(normalizedCode)
                && businessUnitRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new BusinessValidationException("Business unit code '" + normalizedCode + "' is already in use.");
        }

        unit.setOrganization(org);
        unit.setName(request.getName().trim());
        unit.setCode(normalizedCode);
        unit.setManagerName(request.getManagerName().trim());
        unit.setMonthlyBudgetKgCo2(request.getMonthlyBudgetKgCo2());
        return toBusinessUnitDto(businessUnitRepository.save(unit));
    }

    public void deleteBusinessUnit(Long id) {
        BusinessUnit unit = businessUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business unit not found with id: " + id));
        businessUnitRepository.delete(unit);
    }

    private OrganizationDto toOrganizationDto(Organization org) {
        return new OrganizationDto(
                org.getId(),
                org.getName(),
                org.getIndustry(),
                org.getHeadquarters(),
                org.getCreatedAt(),
                org.getBusinessUnits() != null ? org.getBusinessUnits().size() : 0
        );
    }

    private BusinessUnitDto toBusinessUnitDto(BusinessUnit unit) {
        return new BusinessUnitDto(
                unit.getId(),
                unit.getOrganization().getId(),
                unit.getOrganization().getName(),
                unit.getName(),
                unit.getCode(),
                unit.getManagerName(),
                unit.getMonthlyBudgetKgCo2()
        );
    }
}
