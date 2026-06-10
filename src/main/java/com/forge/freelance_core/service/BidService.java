package com.forge.freelance_core.service;

import com.forge.freelance_core.dto.BidCreateDto;
import com.forge.freelance_core.messaging.NotificationProducer;
import com.forge.freelance_core.model.*;
import com.forge.freelance_core.repository.BidRepository;
import com.forge.freelance_core.repository.ProjectRepository;
import com.forge.freelance_core.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Service
public class BidService {
    private final BidRepository bidRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final NotificationProducer notificationProducer;
    private final FinanceService  financeService;

    public BidService(BidRepository bidRepository, ProjectRepository projectRepository, UserRepository userRepository, NotificationProducer notificationProducer, FinanceService financeService) {
        this.bidRepository = bidRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.notificationProducer = notificationProducer;
        this.financeService = financeService;
    }
    @Transactional
    public Bid placeBid(BidCreateDto dto, String freelancerEmail) {
        User freelancer = userRepository.findByEmail(freelancerEmail)
                .orElseThrow(() -> new RuntimeException("Користувача не знайдено"));

        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(()-> new RuntimeException("Проект не знайдено"));

     if (project.getClient().getEmail().equals(freelancerEmail)) {
         throw new IllegalArgumentException("Ви не можете подати ставку на власний проєкт!");
     }

     if (dto.getAmount().compareTo(project.getBudget()) > 0) {
         throw new IllegalArgumentException("Ставка не може перевищувати бюджет проєкту: " + project.getBudget());
     }

     if (project.getStatus() != ProjectStatus.OPEN) {
         throw new IllegalArgumentException("цей проект уже закрито для нових ставок.");
     }

        Bid bid = new Bid();
        bid.setProject(project);
        bid.setFreelancer(freelancer);
        bid.setAmount(dto.getAmount());
        bid.setCoverLetter(dto.getCoverLetter());

        return bidRepository.save(bid);
    }
    @Transactional
    public void acceptBid(Long bidId, String clientEmail) {
   Bid acceptedBid = bidRepository.findById(bidId)
           .orElseThrow(() -> new IllegalArgumentException("Ставку з ID " + bidId + " не знайдено"));
   Project project = acceptedBid.getProject();

   if (!project.getClient().getEmail().equals(clientEmail)) {
       throw new IllegalArgumentException("Доступ заборонено. Ви не є власником цього проекту. ");
   }

   if (project.getStatus() != ProjectStatus.OPEN) {
       throw new IllegalArgumentException("Проєкт уже не є відкритим.");
   }

   financeService.holdFunds(project.getClient().getId(), acceptedBid.getAmount());
   project.setStatus(ProjectStatus.IN_PROGRESS);
   acceptedBid.setStatus(BidStatus.ACCEPTED);

 bidRepository.rejectOtherBids(project.getId(), bidId);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationProducer.sendBidAcceptedNotification(
                        acceptedBid.getFreelancer().getEmail(),
                        project.getTitle()
                );
            }
        });

    }

}
