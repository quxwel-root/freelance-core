package com.forge.freelance_core.repository;

import com.forge.freelance_core.model.Bid;
import com.forge.freelance_core.model.BidStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByFreelancerId(Long freelancerId);
    List<Bid> findByProjectId(Long projectId);
 Optional<Bid> findByProjectIdAndStatus(Long projectId, BidStatus status);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Bid b SET b.status = 'REJECTED' WHERE b.project.id = :projectId AND b.id != :acceptedBidId")
    void rejectOtherBids(@Param("projectId") Long projectId, @Param("acceptedBidId") Long acceptedId);
}
