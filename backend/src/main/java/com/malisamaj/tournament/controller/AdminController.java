
package com.malisamaj.tournament.controller;

import com.malisamaj.tournament.dto.AdminDtos.AdminPlayer;
import com.malisamaj.tournament.dto.AdminDtos.DashboardStats;
import com.malisamaj.tournament.dto.AdminDtos.EligibilityRequest;
import com.malisamaj.tournament.dto.AdminDtos.PaymentStatusRequest;
import com.malisamaj.tournament.dto.AdminDtos.RejectRequest;
import com.malisamaj.tournament.dto.PageResponse;
import com.malisamaj.tournament.dto.PlayerDtos.ImageUploadResponse;
import com.malisamaj.tournament.dto.SettingsDtos.Settings;
import com.malisamaj.tournament.dto.SettingsDtos.SettingsUpdateRequest;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.entity.RegistrationStatus;
import com.malisamaj.tournament.entity.TShirtSize;
import com.malisamaj.tournament.security.AuthUser;
import com.malisamaj.tournament.service.AdminService;
import com.malisamaj.tournament.service.SettingsService;
import com.malisamaj.tournament.service.image.ImageService;
import com.malisamaj.tournament.service.image.StoredImage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final AdminService adminService;
    private final SettingsService settingsService;
    private final ImageService imageService;

    @PostMapping(value = "/settings/payment-qr", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageUploadResponse uploadPaymentQr(@RequestPart("file") MultipartFile file) {

        StoredImage image = imageService.uploadToFolder(
                file,
                "mali-samaj-2027/payment-qr"
        );

        return new ImageUploadResponse(image.url(), image.publicId());
    }

    @GetMapping("/dashboard")
    public DashboardStats dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/players")
    public PageResponse<AdminPlayer> players(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PlayingRole role,
            @RequestParam(required = false) TShirtSize tshirtSize,
            @RequestParam(required = false) RegistrationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return adminService.listPlayers(search, role, tshirtSize, status, page, size);
    }

    @GetMapping("/players/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PlayingRole role,
            @RequestParam(required = false) TShirtSize tshirtSize,
            @RequestParam(required = false) RegistrationStatus status) {

        byte[] file = adminService.exportPlayers(search, role, tshirtSize, status);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"mali-samaj-players-2027.xlsx\"")
                .contentType(XLSX)
                .body(file);
    }

    @PutMapping("/registrations/{id}/approve")
    public AdminPlayer approve(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser admin) {
        return adminService.approve(id, admin.username());
    }

    @PutMapping("/registrations/{id}/reject")
    public AdminPlayer reject(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) RejectRequest body,
            @AuthenticationPrincipal AuthUser admin) {

        String reason = body == null ? null : body.reason();
        return adminService.reject(id, reason, admin.username());
    }

    @PutMapping("/registrations/{id}/eligibility")
    public AdminPlayer eligibility(
            @PathVariable Long id,
            @Valid @RequestBody EligibilityRequest body) {
        return adminService.updateEligibility(id, body);
    }

    @PutMapping("/payments/{id}/status")
    public AdminPlayer paymentStatus(
            @PathVariable Long id,
            @Valid @RequestBody PaymentStatusRequest body,
            @AuthenticationPrincipal AuthUser admin) {
        return adminService.updatePaymentStatus(id, body, admin.username());
    }

    @GetMapping("/settings")
    public Settings getSettings() {
        return settingsService.get();
    }

    @PutMapping("/settings")
    public Settings updateSettings(
            @Valid @RequestBody SettingsUpdateRequest body) {
        return settingsService.update(body);
    }
}
