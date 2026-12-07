package com.malisamaj.tournament.controller;

import com.malisamaj.tournament.dto.SettingsDtos.Settings;
import com.malisamaj.tournament.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class PublicController {

    private final SettingsService settingsService;

    /** Tournament date, location, fee, open/closed flag and rules for the homepage and rules page. */
    @GetMapping("/api/public/settings")
    public Settings settings() {
        return settingsService.get();
    }

    /** Used by Render as the health check. */
    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
