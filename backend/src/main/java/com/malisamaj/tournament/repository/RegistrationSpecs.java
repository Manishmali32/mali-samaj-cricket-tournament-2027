package com.malisamaj.tournament.repository;

import com.malisamaj.tournament.entity.Player;
import com.malisamaj.tournament.entity.PlayingRole;
import com.malisamaj.tournament.entity.Registration;
import com.malisamaj.tournament.entity.RegistrationStatus;
import com.malisamaj.tournament.entity.TShirtSize;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/** Builds optional search filters. Only the filters that are provided are applied. */
public final class RegistrationSpecs {

    private RegistrationSpecs() {
    }

    /**
     * @param search         part of the player name (or mobile number when searchMobile is true)
     * @param searchMobile   admin only. Public pages must never search by mobile number.
     */
    public static Specification<Registration> filter(String search, boolean searchMobile,
                                                     PlayingRole role, TShirtSize size,
                                                     RegistrationStatus status) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            Join<Registration, Player> player = root.join("player");

            if (search != null && !search.isBlank()) {
                String like = "%" + escapeLike(search.trim().toLowerCase()) + "%";
                Predicate byName = cb.like(cb.lower(player.get("fullName")), like, '\\');
                if (searchMobile) {
                    Predicate byMobile = cb.like(player.get("mobile"), "%" + escapeLike(search.trim()) + "%", '\\');
                    predicates.add(cb.or(byName, byMobile));
                } else {
                    predicates.add(byName);
                }
            }
            if (role != null) {
                predicates.add(cb.equal(player.get("playingRole"), role));
            }
            if (size != null) {
                predicates.add(cb.equal(player.get("tshirtSize"), size));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
