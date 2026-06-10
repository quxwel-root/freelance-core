package com.forge.freelance_core.repository;

import com.forge.freelance_core.model.Project;
import com.forge.freelance_core.model.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface ProjectRepository  extends JpaRepository<Project, Long> {
    @Query(value = "SELECT p FROM Project p JOIN FETCH p.client WHERE p.status = 'OPEN'",
    countQuery = "SELECT count(p) FROM Project p WHERE p.status = 'OPEN'")
    Page<Project> findAllOpenProjectsWithClient(Pageable pageable);

    long countByClientIdAndStatus(Long clientId, ProjectStatus status);
}
