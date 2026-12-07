package com.malisamaj.tournament.repository;

import com.malisamaj.tournament.entity.Player;
import com.malisamaj.tournament.entity.TShirtSize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    boolean existsByMobile(String mobile);
    Optional<Player> findByUserId(Long userId);

    @Query("select p.tshirtSize, count(p) from Player p group by p.tshirtSize")
    List<Object[]> countByTshirtSize();

    @Query("select p.playingRole, count(p) from Player p group by p.playingRole")
    List<Object[]> countByPlayingRole();
}
