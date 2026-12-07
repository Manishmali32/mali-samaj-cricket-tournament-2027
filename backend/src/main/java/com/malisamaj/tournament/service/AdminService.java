package com.malisamaj.tournament.service;

import com.malisamaj.tournament.dto.AdminDtos.AdminPlayer;
import com.malisamaj.tournament.dto.AdminDtos.DashboardStats;
import com.malisamaj.tournament.dto.AdminDtos.EligibilityRequest;
import com.malisamaj.tournament.dto.AdminDtos.PaymentStatusRequest;
import com.malisamaj.tournament.dto.PageResponse;
import com.malisamaj.tournament.entity.AuctionEligibility;
import com.malisamaj.tournament.entity.PaymentStatus;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.entity.Registration;
import com.malisamaj.tournament.entity.RegistrationStatus;
import com.malisamaj.tournament.entity.TShirtSize;
import com.malisamaj.tournament.exception.ApiException;
import com.malisamaj.tournament.repository.PaymentRepository;
import com.malisamaj.tournament.repository.PlayerRepository;
import com.malisamaj.tournament.repository.RegistrationRepository;
import com.malisamaj.tournament.repository.RegistrationSpecs;
import com.malisamaj.tournament.service.payment.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Everything the admin dashboard can do. */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final RegistrationRepository registrationRepository;
    private final PlayerRepository playerRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final SettingsService settingsService;
    private final ExcelExportService excelExportService;

    @Transactional(readOnly = true)
    public DashboardStats dashboard() {
        Map<String, Long> sizes = new LinkedHashMap<>();
        for (TShirtSize size : TShirtSize.values()) {
            sizes.put(size.name(), 0L);
        }
        for (Object[] row : playerRepository.countByTshirtSize()) {
            sizes.put(((TShirtSize) row[0]).name(), (Long) row[1]);
        }

        Map<String, Long> roles = new LinkedHashMap<>();
        for (PlayingRole role : PlayingRole.values()) {
            roles.put(role.name(), 0L);
        }
        for (Object[] row : playerRepository.countByPlayingRole()) {
            roles.put(((PlayingRole) row[0]).name(), (Long) row[1]);
        }

        return new DashboardStats(
                registrationRepository.count(),
                registrationRepository.countByStatus(RegistrationStatus.PENDING),
                registrationRepository.countByStatus(RegistrationStatus.APPROVED),
                registrationRepository.countByStatus(RegistrationStatus.REJECTED),
                paymentRepository.countByStatus(PaymentStatus.PAID),
                registrationRepository.countByAuctionEligibility(AuctionEligibility.ELIGIBLE),
                sizes, roles, settingsService.getEntity().isRegistrationOpen());
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminPlayer> listPlayers(String search, PlayingRole role, TShirtSize size,
                                                 RegistrationStatus status, int page, int pageSize) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(pageSize, 1), 100);
        Page<Registration> result = registrationRepository.findAll(
                RegistrationSpecs.filter(search, true, role, size, status),
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result, Mappers::toAdmin);
    }

    @Transactional(readOnly = true)
    public byte[] exportPlayers(String search, PlayingRole role, TShirtSize size, RegistrationStatus status) {
        List<Registration> all = registrationRepository.findAll(
                RegistrationSpecs.filter(search, true, role, size, status),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return excelExportService.export(all.stream().map(Mappers::toAdmin).toList());
    }

    @Transactional
    public AdminPlayer approve(Long registrationId, String adminUsername) {
        Registration r = find(registrationId);
        r.setStatus(RegistrationStatus.APPROVED);
        r.setRejectionReason(null);
        r.setReviewedBy(adminUsername);
        r.setReviewedAt(Instant.now());
        if (r.getAuctionEligibility() == AuctionEligibility.NOT_ELIGIBLE) {
            r.setAuctionEligibility(AuctionEligibility.PENDING); // re-approved after an earlier rejection
        }
        return Mappers.toAdmin(r);
    }

    @Transactional
    public AdminPlayer reject(Long registrationId, String reason, String adminUsername) {
        Registration r = find(registrationId);
        r.setStatus(RegistrationStatus.REJECTED);
        r.setRejectionReason(reason == null || reason.isBlank() ? null : reason.trim());
        r.setReviewedBy(adminUsername);
        r.setReviewedAt(Instant.now());
        r.setAuctionEligibility(AuctionEligibility.NOT_ELIGIBLE);
        return Mappers.toAdmin(r);
    }

    /** Manual payment verification. If a PAID payment is changed back, auction eligibility is reset. */
    @Transactional
    public AdminPlayer updatePaymentStatus(Long paymentId, PaymentStatusRequest request, String adminUsername) {
        Registration r = registrationRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> ApiException.notFound("Payment not found."));
        paymentService.applyManualStatus(r.getPayment(), request.status(), request.reference(), adminUsername);
        if (request.status() != PaymentStatus.PAID && r.getAuctionEligibility() == AuctionEligibility.ELIGIBLE) {
            r.setAuctionEligibility(AuctionEligibility.PENDING);
        }
        return Mappers.toAdmin(r);
    }

    /** A player can be ELIGIBLE only when the registration is APPROVED and the payment is PAID. */
    @Transactional
    public AdminPlayer updateEligibility(Long registrationId, EligibilityRequest request) {
        Registration r = find(registrationId);
        if (request.eligibility() == AuctionEligibility.ELIGIBLE) {
            if (r.getStatus() != RegistrationStatus.APPROVED) {
                throw ApiException.badRequest("Approve the registration before marking the player eligible.");
            }
            if (r.getPayment().getStatus() != PaymentStatus.PAID) {
                throw ApiException.badRequest("Verify the payment before marking the player eligible.");
            }
        }
        r.setAuctionEligibility(request.eligibility());
        return Mappers.toAdmin(r);
    }

    private Registration find(Long id) {
        return registrationRepository.findWithDetailsById(id)
                .orElseThrow(() -> ApiException.notFound("Registration not found."));
    }
}
