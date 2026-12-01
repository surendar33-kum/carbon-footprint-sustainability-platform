package com.team15.carbon.repository;

import com.team15.carbon.model.EmissionCategory;
import com.team15.carbon.model.EmissionFactor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmissionFactorRepository extends JpaRepository<EmissionFactor, Long> {

    Optional<EmissionFactor> findByActivityTypeIgnoreCase(String activityType);

    List<EmissionFactor> findByCategoryOrderByDisplayNameAsc(EmissionCategory category);

    List<EmissionFactor> findAllByOrderByCategoryAscDisplayNameAsc();
}
