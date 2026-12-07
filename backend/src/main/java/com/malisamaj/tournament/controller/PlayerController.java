package com.malisamaj.tournament.controller;

import com.malisamaj.tournament.dto.PageResponse;
import com.malisamaj.tournament.dto.PlayerDtos.PlayerProfile;
import com.malisamaj.tournament.dto.PlayerDtos.PublicPlayer;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.security.AuthUser;
import com.malisamaj.tournament.service.PlayerService;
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

    /** Public: approved players, safe fields only. */
    @GetMapping
    public PageResponse<PublicPlayer> list(@RequestParam(required = false) String search,
                                           @RequestParam(required = false) PlayingRole role,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "12") int size) {
        return playerService.listPublic(search, role, page, size);
    }

    /** The logged-in player's own profile. */
    @GetMapping("/me")
    public PlayerProfile me(@AuthenticationPrincipal AuthUser user) {
        return playerService.getMyProfile(user.id());
    }

    /** The logged-in player changes their photograph (the only thing a player may edit). */
    @PutMapping(value = "/me/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PlayerProfile changePhoto(@AuthenticationPrincipal AuthUser user,
                                     @RequestPart("photo") MultipartFile photo) {
        return playerService.replaceMyPhoto(user.id(), photo);
    }

    @GetMapping("/{id:\\d+}")
    public PublicPlayer get(@PathVariable Long id) {
        return playerService.getPublic(id);
    }
}
