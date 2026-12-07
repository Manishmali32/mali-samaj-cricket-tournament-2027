package com.malisamaj.tournament.service;

import com.malisamaj.tournament.dto.SettingsDtos.Settings;
import com.malisamaj.tournament.dto.SettingsDtos.SettingsUpdateRequest;
import com.malisamaj.tournament.entity.TournamentSettings;
import com.malisamaj.tournament.exception.ApiException;
import com.malisamaj.tournament.repository.TournamentSettingsRepository;
import com.malisamaj.tournament.service.payment.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Reads and updates the editable tournament values (date, location, open/closed, rules). */
@Service
@RequiredArgsConstructor
public class SettingsService {

    // Plain text only (no special symbols) so the very first save works on any database encoding.
    private static final String DEFAULT_RULES = String.join("\n", List.of(
            "Registration is mandatory for every player who wishes to take part.",
            "Each player must provide accurate and truthful information.",
            "The registration fee is Rs. 300 per player.",
            "Players must follow tournament discipline and respect organizers, umpires and fellow players.",
            "Auction eligibility depends on registration approval and verified payment.",
            "The tournament organizers have the final decision on eligibility."));

    private final TournamentSettingsRepository repository;
    private final PaymentService paymentService;

    /** Returns the single settings row, creating it with default values the first time. */
    @Transactional
    public TournamentSettings getEntity() {
        List<TournamentSettings> all = repository.findAll();
        if (!all.isEmpty()) {
            return all.get(0);
        }
        TournamentSettings s = new TournamentSettings();
        s.setTournamentDate("15 - 25 JAN 2027");
        s.setTournamentLocation("PUNE, MAHARASHTRA");
        s.setRegistrationOpen(true);
        s.setRules(DEFAULT_RULES);
        return repository.save(s);
    }

    @Transactional
    public Settings get() {
        return toDto(getEntity());
    }


@Transactional
public Settings update(SettingsUpdateRequest req) {
    TournamentSettings s = getEntity();

    s.setTournamentDate(req.tournamentDate().trim());
    s.setTournamentLocation(req.tournamentLocation().trim());
    s.setRegistrationOpen(req.registrationOpen());
    s.setRules(req.rules().trim());

    if (req.qrImageUrl() != null) {
    s.setQrImageUrl(req.qrImageUrl().trim());
}
    if (req.upiId() != null) {
        s.setUpiId(req.upiId().trim());
    }

    if (req.receiverName() != null) {
        s.setReceiverName(req.receiverName().trim());
    }

    return toDto(repository.save(s));
}


    @Transactional
    public void assertRegistrationOpen() {
        if (!getEntity().isRegistrationOpen()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Player registration is currently closed.");
        }
    }

   
private Settings toDto(TournamentSettings s) {
    return new Settings(
            s.getTournamentDate(),
            s.getTournamentLocation(),
            s.isRegistrationOpen(),
            paymentService.getRegistrationFee(),
            s.getRules(),
            s.getUpiId(),
            s.getReceiverName(),
            s.getQrImageUrl()
    );
}

}
