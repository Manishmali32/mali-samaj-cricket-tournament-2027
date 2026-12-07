package com.malisamaj.tournament.repository;

import com.malisamaj.tournament.entity.TournamentSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TournamentSettingsRepository extends JpaRepository<TournamentSettings, Long> {
}
