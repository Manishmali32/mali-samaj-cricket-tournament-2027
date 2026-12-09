
package com.malisamaj.tournament.service;

import com.malisamaj.tournament.dto.PageResponse;
import com.malisamaj.tournament.dto.PlayerDtos.PlayerProfile;
import com.malisamaj.tournament.dto.PlayerDtos.PublicPlayer;
import com.malisamaj.tournament.dto.PlayerDtos.UpdateMyProfileRequest;
import com.malisamaj.tournament.entity.Player;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.entity.Registration;
import com.malisamaj.tournament.entity.RegistrationStatus;
import com.malisamaj.tournament.exception.ApiException;
import com.malisamaj.tournament.repository.PlayerRepository;
import com.malisamaj.tournament.repository.RegistrationRepository;
import com.malisamaj.tournament.repository.RegistrationSpecs;
import com.malisamaj.tournament.service.image.ImageService;
import com.malisamaj.tournament.service.image.StoredImage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final RegistrationRepository registrationRepository;
    private final ImageService imageService;

    @Transactional(readOnly = true)
    public PageResponse<PublicPlayer> listPublic(
            String search, PlayingRole role, int page, int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        Page<Registration> result = registrationRepository.findAll(
                RegistrationSpecs.filter(
                        search, false, role, null, RegistrationStatus.APPROVED),
                PageRequest.of(
                        safePage,
                        safeSize,
                        Sort.by("player.fullName").ascending()));

        return PageResponse.from(result, Mappers::toPublic);
    }

    @Transactional(readOnly = true)
    public PublicPlayer getPublic(Long playerId) {
        Registration registration = registrationRepository.findByPlayerId(playerId)
                .filter(r -> r.getStatus() == RegistrationStatus.APPROVED)
                .orElseThrow(() -> ApiException.notFound("Player not found."));

        return Mappers.toPublic(registration);
    }

    @Transactional(readOnly = true)
    public PlayerProfile getMyProfile(Long userId) {
        Player player = playerRepository.findByUserId(userId)
                .orElseThrow(() -> ApiException.notFound("Player profile not found."));

        return Mappers.toProfile(player);
    }

    /**
     * Updates only the authenticated player's personal details.
     * Registration, payment, approval status and mobile are untouched.
     */
    @Transactional
    public PlayerProfile updateMyProfile(
            Long userId,
            UpdateMyProfileRequest request,
            MultipartFile photo) {

        Player player = playerRepository.findByUserId(userId)
                .orElseThrow(() -> ApiException.notFound("Player profile not found."));

        StoredImage newImage = null;

        if (photo != null && !photo.isEmpty()) {
            newImage = imageService.upload(photo);
        }

        String oldPhotoPublicId = player.getPhotoPublicId();

        player.setFullName(request.fullName().trim());
        player.setDateOfBirth(request.dateOfBirth());
        player.setEmail(
                request.email() == null || request.email().isBlank()
                        ? null
                        : request.email().trim());
        player.setAddress(request.address().trim());
        player.setCity(request.city().trim());
        player.setTshirtSize(request.tshirtSize());
        player.setPlayingRole(request.playingRole());
        player.setBattingStyle(request.battingStyle());
        player.setBowlingStyle(request.bowlingStyle());

        if (newImage != null) {
            player.setPhotoUrl(newImage.url());
            player.setPhotoPublicId(newImage.publicId());
            imageService.delete(oldPhotoPublicId);
        }

        return Mappers.toProfile(player);
    }

    @Transactional
    public PlayerProfile replaceMyPhoto(Long userId, MultipartFile file) {
        Player player = playerRepository.findByUserId(userId)
                .orElseThrow(() -> ApiException.notFound("Player profile not found."));

        String oldPublicId = player.getPhotoPublicId();

        StoredImage image = imageService.upload(file);

        player.setPhotoUrl(image.url());
        player.setPhotoPublicId(image.publicId());

        imageService.delete(oldPublicId);

        return Mappers.toProfile(player);
    }
}
