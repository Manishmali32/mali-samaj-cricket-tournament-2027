
package com.malisamaj.tournament.controller;

import com.malisamaj.tournament.dto.PageResponse;
import com.malisamaj.tournament.dto.PlayerDtos.PlayerProfile;
import com.malisamaj.tournament.dto.PlayerDtos.PublicPlayer;
import com.malisamaj.tournament.dto.PlayerDtos.UpdateMyProfileRequest;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.security.AuthUser;
import com.malisamaj.tournament.service.PlayerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    @GetMapping
    public PageResponse<PublicPlayer> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PlayingRole role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        return playerService.listPublic(search, role, page, size);
    }

    @GetMapping("/me")
    public PlayerProfile me(@AuthenticationPrincipal AuthUser user) {
        return playerService.getMyProfile(user.id());
    }

    @PutMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PlayerProfile updateMyProfile(
            @AuthenticationPrincipal AuthUser user,
            @RequestPart("data") @Valid UpdateMyProfileRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {

        return playerService.updateMyProfile(user.id(), request, photo);
    }

    @PutMapping(value = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PlayerProfile changePhoto(
            @AuthenticationPrincipal AuthUser user,
            @RequestPart("photo") MultipartFile photo) {

        return playerService.replaceMyPhoto(user.id(), photo);
    }

    @GetMapping("/{id:\\d+}")
    public PublicPlayer get(@PathVariable Long id) {
        return playerService.getPublic(id);
    }
}
