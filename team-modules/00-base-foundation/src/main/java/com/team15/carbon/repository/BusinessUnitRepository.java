package com.team15.carbon.repository;

import com.team15.carbon.model.BusinessUnit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessUnitRepository extends JpaRepository<BusinessUnit, Long> {

    @EntityGraph(attributePaths = {"organization"})
    List<BusinessUnit> findAllByOrderByNameAsc();

    @EntityGraph(attributePaths = {"organization"})
    Optional<BusinessUnit> findWithOrganizationById(Long id);

    @EntityGraph(attributePaths = {"organization"})
    List<BusinessUnit> findByOrganizationIdOrderByNameAsc(Long organizationId);

    boolean existsByCodeIgnoreCase(String code);
}
