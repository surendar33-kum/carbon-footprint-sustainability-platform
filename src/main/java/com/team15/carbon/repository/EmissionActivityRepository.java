package com.team15.carbon.repository;

import com.team15.carbon.model.EmissionActivity;
import com.team15.carbon.model.EmissionCategory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmissionActivityRepository extends JpaRepository<EmissionActivity, Long> {

    @EntityGraph(attributePaths = {"businessUnit", "businessUnit.organization"})
    List<EmissionActivity> findAllByOrderByActivityDateDescIdDesc();

    @EntityGraph(attributePaths = {"businessUnit", "businessUnit.organization"})
    List<EmissionActivity> findTop10ByOrderByActivityDateDescIdDesc();

    @EntityGraph(attributePaths = {"businessUnit", "businessUnit.organization"})
    List<EmissionActivity> findByHighEmissionTrueOrderByActivityDateDescIdDesc();

    @EntityGraph(attributePaths = {"businessUnit", "businessUnit.organization"})
    @Query("SELECT a FROM EmissionActivity a "
            + "WHERE (:businessUnitId IS NULL OR a.businessUnit.id = :businessUnitId) "
            + "AND (:category IS NULL OR a.category = :category) "
            + "AND (:highEmissionOnly = false OR a.highEmission = true) "
            + "ORDER BY a.activityDate DESC, a.id DESC")
    List<EmissionActivity> findFiltered(
            @Param("businessUnitId") Long businessUnitId,
            @Param("category") EmissionCategory category,
            @Param("highEmissionOnly") boolean highEmissionOnly);

    List<EmissionActivity> findByActivityTypeIgnoreCase(String activityType);
}
