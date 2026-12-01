package com.team15.carbon.service;

import com.team15.carbon.dto.EmissionActivityDto;
import com.team15.carbon.dto.EnergyConsumptionRequest;
import com.team15.carbon.dto.TransportOperationalRequest;
import com.team15.carbon.exception.BusinessValidationException;
import com.team15.carbon.exception.ResourceNotFoundException;
import com.team15.carbon.model.BusinessUnit;
import com.team15.carbon.model.EmissionActivity;
import com.team15.carbon.model.EmissionCategory;
import com.team15.carbon.model.EmissionFactor;
import com.team15.carbon.repository.BusinessUnitRepository;
import com.team15.carbon.repository.EmissionActivityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Service handling ingestion, automatic CO2e calculation, filtering, and retrieval of emission activities.
 */
@Service
@Transactional
public class EmissionActivityService {

    private static final Set<EmissionCategory> ENERGY_CATEGORIES =
            EnumSet.of(EmissionCategory.ELECTRICITY, EmissionCategory.FUEL);

    private static final Set<EmissionCategory> TRANSPORT_OPERATIONAL_CATEGORIES =
            EnumSet.of(EmissionCategory.TRANSPORT, EmissionCategory.OPERATIONAL);

    private final EmissionActivityRepository activityRepository;
    private final BusinessUnitRepository businessUnitRepository;
    private final EmissionFactorService emissionFactorService;
    private final EmissionCalculationService calculationService;

    public EmissionActivityService(
            EmissionActivityRepository activityRepository,
            BusinessUnitRepository businessUnitRepository,
            EmissionFactorService emissionFactorService,
            EmissionCalculationService calculationService) {
        this.activityRepository = activityRepository;
        this.businessUnitRepository = businessUnitRepository;
        this.emissionFactorService = emissionFactorService;
        this.calculationService = calculationService;
    }

    public EmissionActivityDto logEnergyActivity(EnergyConsumptionRequest request) {
        BusinessUnit businessUnit = findBusinessUnit(request.getBusinessUnitId());
        EmissionFactor factor = emissionFactorService.getFactorEntityByActivityType(request.getActivityType());
        if (!ENERGY_CATEGORIES.contains(factor.getCategory())) {
            throw new BusinessValidationException(
                    "Activity type '" + request.getActivityType() + "' is not an electricity or fuel source.");
        }

        EmissionActivity activity = new EmissionActivity();
        activity.setBusinessUnit(businessUnit);
        activity.setActivityType(factor.getActivityType());
        activity.setDescription(request.getDescription().trim());
        activity.setQuantity(request.getQuantity());
        activity.setActivityDate(request.getActivityDate());
        calculationService.applyCalculation(activity, factor);

        return toDto(activityRepository.save(activity));
    }

    public EmissionActivityDto logTransportOrOperationalActivity(TransportOperationalRequest request) {
        BusinessUnit businessUnit = findBusinessUnit(request.getBusinessUnitId());
        EmissionFactor factor = emissionFactorService.getFactorEntityByActivityType(request.getActivityType());
        if (!TRANSPORT_OPERATIONAL_CATEGORIES.contains(factor.getCategory())) {
            throw new BusinessValidationException(
                    "Activity type '" + request.getActivityType() + "' is not a transportation or operational source.");
        }

        EmissionActivity activity = new EmissionActivity();
        activity.setBusinessUnit(businessUnit);
        activity.setActivityType(factor.getActivityType());
        activity.setDescription(request.getDescription().trim());
        activity.setQuantity(request.getQuantity());
        activity.setActivityDate(request.getActivityDate());
        activity.setVehicleType(normalizeVehicleType(factor.getCategory(), request.getVehicleType()));
        calculationService.applyCalculation(activity, factor);

        return toDto(activityRepository.save(activity));
    }

    @Transactional(readOnly = true)
    public List<EmissionActivityDto> getAllActivities() {
        return activityRepository.findAllByOrderByActivityDateDescIdDesc().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmissionActivityDto> getFilteredActivities(
            Long businessUnitId, EmissionCategory category, boolean highEmissionOnly) {
        return activityRepository.findFiltered(businessUnitId, category, highEmissionOnly).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmissionActivityDto> getRecentActivities() {
        return activityRepository.findTop10ByOrderByActivityDateDescIdDesc().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmissionActivityDto> getHighEmissionActivities() {
        return activityRepository.findByHighEmissionTrueOrderByActivityDateDescIdDesc().stream()
                .map(this::toDto)
                .toList();
    }

    public void deleteActivity(Long id) {
        EmissionActivity activity = activityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emission activity not found with id: " + id));
        activityRepository.delete(activity);
    }

    private BusinessUnit findBusinessUnit(Long businessUnitId) {
        return businessUnitRepository.findWithOrganizationById(businessUnitId)
                .orElseThrow(() -> new ResourceNotFoundException("Business unit not found with id: " + businessUnitId));
    }

    private String normalizeVehicleType(EmissionCategory category, String vehicleType) {
        if (vehicleType != null && !vehicleType.isBlank()) {
            return vehicleType.trim();
        }
        return category == EmissionCategory.TRANSPORT ? "Standard Fleet Vehicle" : "Facility Equipment";
    }

    public EmissionActivityDto toDto(EmissionActivity activity) {
        return new EmissionActivityDto(
                activity.getId(),
                activity.getBusinessUnit().getId(),
                activity.getBusinessUnit().getName(),
                activity.getBusinessUnit().getOrganization().getName(),
                activity.getCategory(),
                activity.getCategory().getDisplayName(),
                activity.getActivityType(),
                activity.getDescription(),
                activity.getQuantity(),
                activity.getUnit(),
                activity.getVehicleType(),
                activity.getActivityDate(),
                activity.getEmissionFactorApplied(),
                activity.getCo2eKg(),
                activity.getCo2eMetricTons(),
                activity.isHighEmission()
        );
    }
}
