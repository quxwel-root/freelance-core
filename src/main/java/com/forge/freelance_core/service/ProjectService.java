package com.forge.freelance_core.service;

import com.forge.freelance_core.dto.ProjectCreateDto;
import com.forge.freelance_core.dto.ProjectResponseDto;
import com.forge.freelance_core.model.*;
import com.forge.freelance_core.repository.BidRepository;
import com.forge.freelance_core.repository.ProjectRepository;
import com.forge.freelance_core.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final FinanceService financeService;
    private final BidRepository bidRepository;

    public ProjectService(ProjectRepository projectRepository,
                          UserRepository userRepository,
                          FinanceService financeService,
                          BidRepository bidRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.financeService = financeService;
        this.bidRepository = bidRepository;
    }

    @Transactional
    public Project createProject(ProjectCreateDto dto, String clientEmail) {
        User client = userRepository.findByEmail(clientEmail)
                .orElseThrow(() -> new IllegalArgumentException("Клієнта не знайдено"));

        if (client.getAccountType() == AccountType.REGULAR) {
            long openProjectsCount = projectRepository.countByClientIdAndStatus(client.getId(), ProjectStatus.OPEN);

            if (openProjectsCount >= 3) {
                throw new IllegalArgumentException("Обмеження REGULAR-акаунту: не можна мати більше 3 проєктів одночасно. Купіть PRO.");
            }
        }

        Project project = new Project();
        project.setTitle(dto.getTitle());
        project.setDescription(dto.getDescription());
        project.setBudget(dto.getBudget());
        project.setClient(client);

        return projectRepository.save(project);
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponseDto> getAllOpenProjects(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Project> projects = projectRepository.findAllOpenProjectsWithClient(pageable);

        return projects.map(project -> new ProjectResponseDto(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getBudget(),
                project.getStatus(),
                project.getClient().getEmail(),
                project.getCreatedAt()
        ));
    }

    @Transactional
    public void completeProject(Long projectId, String clientEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Проєкт з ID " + projectId + " не знайдено"));

        if (!project.getClient().getEmail().equals(clientEmail)) {
            throw new IllegalArgumentException("Доступ заборонено. Ви не є власником цього проекту!");
        }
        if (project.getStatus() != ProjectStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Не можна завершити проєкт, який не перебуває в статусі IN_PROGRESS. Поточний статус: " + project.getStatus());
        }

        Bid acceptedBid = bidRepository.findByProjectIdAndStatus(projectId, BidStatus.ACCEPTED)
                .orElseThrow(() -> new IllegalStateException("Критична помилка: проєкт у процесі, але прийнятої ставки не знайдено."));

        financeService.releaseFunds(
                project.getClient().getId(),
                acceptedBid.getFreelancer().getId(),
                acceptedBid.getAmount()
        );
        project.setStatus(ProjectStatus.COMPLETED);
    }
}