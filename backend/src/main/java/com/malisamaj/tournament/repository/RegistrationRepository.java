package com.malisamaj.tournament.repository;

import com.malisamaj.tournament.entity.AuctionEligibility;
import com.malisamaj.tournament.entity.Registration;
import com.malisamaj.tournament.entity.RegistrationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository
        extends JpaRepository<Registration, Long>, JpaSpecificationExecutor<Registration> {

    // The entity graphs load player (and payment) together with the registration,
    // so listing many rows does not fire one extra query per row.

    @Override
    @EntityGraph(attributePaths = {"player", "payment"})
    Page<Registration> findAll(Specification<Registration> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"player", "payment"})
    List<Registration> findAll(Specification<Registration> spec, Sort sort);

    @EntityGraph(attributePaths = {"player", "payment"})
    Optional<Registration> findByPlayerId(Long playerId);

    @EntityGraph(attributePaths = {"player", "payment"})
    Optional<Registration> findByPlayerUserId(Long userId);

    @EntityGraph(attributePaths = {"player", "payment"})
    Optional<Registration> findByPaymentId(Long paymentId);

    @EntityGraph(attributePaths = {"player", "payment"})
    Optional<Registration> findWithDetailsById(Long id);

    long countByStatus(RegistrationStatus status);

    long countByAuctionEligibility(AuctionEligibility eligibility);
}
