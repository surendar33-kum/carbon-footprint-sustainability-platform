package com.team15.carbon.service;

import com.team15.carbon.dto.EmissionFactorDto;
import com.team15.carbon.dto.EmissionFactorUpdateRequest;
import com.team15.carbon.exception.ResourceNotFoundException;
import com.team15.carbon.model.EmissionActivity;
import com.team15.carbon.model.EmissionCategory;
import com.team15.carbon.model.EmissionFactor;
import com.team15.carbon.repository.EmissionActivityRepository;
import com.team15.carbon.repository.EmissionFactorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service managing configurable emission factors and high-emission thresholds.
 */
@Service
@Transactional
public class EmissionFactorService {

    private final EmissionFactorRepository emissionFactorRepository;
    private final EmissionActivityRepository emissionActivityRepository;
    private final EmissionCalculationService calculationService;

    public EmissionFactorService(
            EmissionFactorRepository emissionFactorRepository,
            EmissionActivityRepository emissionActivityRepository,
            EmissionCalculationService calculationService) {
        this.emissionFactorRepository = emissionFactorRepository;
        this.emissionActivityRepository = emissionActivityRepository;
        this.calculationService = calculationService;
    }

    @Transactional(readOnly = true)
    public List<EmissionFactorDto> getAllFactors() {
        return emissionFactorRepository.findAllByOrderByCategoryAscDisplayNameAsc().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmissionFactorDto> getFactorsByCategories(List<EmissionCategory> categories) {
        return emissionFactorRepository.findAllByOrderByCategoryAscDisplayNameAsc().stream()
                .filter(factor -> categories.contains(factor.getCategory()))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmissionFactor getFactorEntityByActivityType(String activityType) {
        return emissionFactorRepository.findByActivityTypeIgnoreCase(activityType)
                .orElseThrow(() -> new ResourceNotFoundException("Emission factor not found for activity type: " + activityType));
    }

    public EmissionFactorDto updateFactor(Long id, EmissionFactorUpdateRequest request) {
        EmissionFactor factor = emissionFactorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emission factor not found with id: " + id));

        factor.setFactorKgCo2PerUnit(request.getFactorKgCo2PerUnit());
        factor.setHighEmissionThresholdKg(request.getHighEmissionThresholdKg());
        EmissionFactor saved = emissionFactorRepository.save(factor);

        if (request.isRecalculateExisting()) {
            List<EmissionActivity> matchingActivities =
                    emissionActivityRepository.findByActivityTypeIgnoreCase(saved.getActivityType());
            for (EmissionActivity activity : matchingActivities) {
                calculationService.applyCalculation(activity, saved);
            }
            emissionActivityRepository.saveAll(matchingActivities);
        }

        return toDto(saved);
    }

    private EmissionFactorDto toDto(EmissionFactor factor) {
        return new EmissionFactorDto(
                factor.getId(),
                factor.getActivityType(),
                factor.getDisplayName(),
                factor.getCategory(),
                factor.getUnit(),
                factor.getFactorKgCo2PerUnit(),
                factor.getHighEmissionThresholdKg(),
                factor.getUpdatedAt()
        );
    }
}
