package com.forge.freelance_core.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bids")
@Getter
@Setter
@NoArgsConstructor
public class Bid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "freelancer_id", nullable = false)
    private User freelancer;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String coverLetter;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

   @Enumerated(EnumType.STRING)
   @Column(nullable = false, length = 20)
   private BidStatus status = BidStatus.PENDING;

    @PrePersist
    protected  void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
