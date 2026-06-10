package com.forge.freelance_core.service;

import com.forge.freelance_core.dto.ReviewCreateDto;
import com.forge.freelance_core.model.*;
import com.forge.freelance_core.repository.BidRepository;
import com.forge.freelance_core.repository.ProjectRepository;
import com.forge.freelance_core.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ProjectRepository projectRepository;
    private final BidRepository bidRepository;

    public ReviewService(ReviewRepository reviewRepository, ProjectRepository projectRepository, BidRepository bidRepository) {
        this.reviewRepository = reviewRepository;
        this.bidRepository = bidRepository;
        this.projectRepository = projectRepository;
    }
    @Transactional
    public void leaveReview(ReviewCreateDto dto, String clientEmail) {
        Project project = projectRepository.findById(dto.projectId())
                .orElseThrow(() -> new IllegalArgumentException("Проєкт не знайдено"));

        if (!project.getClient().getEmail().equals(clientEmail)) {
            throw new IllegalArgumentException("Доступ заборонено. Ви не є власником цього проєкту.");
        }

        if (project.getStatus() != ProjectStatus.COMPLETED) {
            throw new IllegalArgumentException("Неможливо залишити відгук. Проєкт ще не завершено. Поточний статус: " +project.getStatus());
        }

      Bid acceptedBid = bidRepository.findByProjectIdAndStatus(project.getId(), BidStatus.ACCEPTED)
              .orElseThrow(() -> new IllegalArgumentException("Критична помилка: проєкт завершено, але прийняту ставку фрілансера не знайдено"));
        User freelancer = acceptedBid.getFreelancer();
        Review review = new Review();
        review.setProject(project);
        review.setReviewer(project.getClient());
        review.setReviewed(freelancer);
        review.setRating(dto.rating());
        review.setComment(dto.comment());

        reviewRepository.save(review);

    }
}
