package com.forge.freelance_core.controller;

import com.forge.freelance_core.dto.BidCreateDto;
import com.forge.freelance_core.dto.ProjectCreateDto;
import com.forge.freelance_core.dto.ProjectResponseDto;
import com.forge.freelance_core.service.BidService;
import com.forge.freelance_core.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;
    private final BidService bidService;

    public ProjectController(ProjectService projectService, BidService bidService) {
        this.projectService = projectService;
        this.bidService = bidService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Map<String, String>> createProject(@Valid @RequestBody ProjectCreateDto dto, Authentication auth) {
        projectService.createProject(dto, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Проєкт успішно створено!"));
    }

    @PostMapping("/bid")
    @PreAuthorize("hasRole('FREELANCER')")
    public ResponseEntity<Map<String, String>> placeBid(@Valid @RequestBody BidCreateDto dto, Authentication auth) {
        bidService.placeBid(dto, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Ставку успішно розміщено!"));
    }

    @GetMapping("/open")
    public ResponseEntity<Page<ProjectResponseDto>> getOpenProjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<ProjectResponseDto> projects = projectService.getAllOpenProjects(page, size);
        return ResponseEntity.ok(projects);
    }

    @PostMapping("/accept-bid/{bidId}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Map<String, String>> acceptBid(@PathVariable Long bidId, Authentication auth) {
        bidService.acceptBid(bidId, auth.getName());
        return ResponseEntity.ok(Map.of("message", "Ставку успішно прийнято! Проєкт переведено в статус IN_PROGRESS."));
    }

    @PostMapping("/{projectId}/complete")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Map<String, String>> completeProject(@PathVariable Long projectId, Authentication auth) {
        projectService.completeProject(projectId, auth.getName());
        return ResponseEntity.ok(Map.of("message", "Проєкт успішно завершено! Роботу прийнято."));
    }
}