
package com.malisamaj.tournament.service;

import com.malisamaj.tournament.dto.AuthDtos.RegisterRequest;
import com.malisamaj.tournament.dto.PlayerDtos.MyRegistration;
import com.malisamaj.tournament.entity.Payment;
import com.malisamaj.tournament.entity.Player;
import com.malisamaj.tournament.entity.Registration;
import com.malisamaj.tournament.entity.Role;
import com.malisamaj.tournament.entity.User;
import com.malisamaj.tournament.exception.ApiException;
import com.malisamaj.tournament.repository.PlayerRepository;
import com.malisamaj.tournament.repository.RegistrationRepository;
import com.malisamaj.tournament.repository.UserRepository;
import com.malisamaj.tournament.service.image.ImageService;
import com.malisamaj.tournament.service.image.StoredImage;
import com.malisamaj.tournament.service.payment.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private static final String DUPLICATE_MESSAGE =
            "This mobile number is already registered. Please log in instead.";

    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final RegistrationRepository registrationRepository;
    private final PasswordEncoder passwordEncoder;
    private final SettingsService settingsService;
    private final PaymentService paymentService;
    private final ImageService imageService;
    private final PlatformTransactionManager transactionManager;

    public User registerNewPlayer(
            RegisterRequest request,
            MultipartFile photo,
            MultipartFile paymentReceipt
    ) {
        settingsService.assertRegistrationOpen();

        if (!request.password().equals(request.confirmPassword())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Passwords do not match.",
                    Map.of("confirmPassword", "Passwords do not match.")
            );
        }

        if (userRepository.existsByUsername(request.mobile())
                || playerRepository.existsByMobile(request.mobile())) {
            throw duplicate();
        }

        StoredImage playerImage = imageService.upload(photo);
        StoredImage receiptImage = null;

        try {
            receiptImage = imageService.uploadToFolder(
                    paymentReceipt,
                    "mali-samaj/payment-receipts"
            );

            StoredImage finalReceiptImage = receiptImage;

            return new TransactionTemplate(transactionManager)
                    .execute(status -> persist(
                            request,
                            playerImage,
                            finalReceiptImage
                    ));

        } catch (DataIntegrityViolationException e) {
            imageService.delete(playerImage.publicId());

            if (receiptImage != null) {
                imageService.delete(receiptImage.publicId());
            }

            throw duplicate();

        } catch (RuntimeException e) {
            imageService.delete(playerImage.publicId());

            if (receiptImage != null) {
                imageService.delete(receiptImage.publicId());
            }

            throw e;
        }
    }

    private User persist(
            RegisterRequest request,
            StoredImage playerImage,
            StoredImage receiptImage
    ) {
        User user = new User();
        user.setUsername(request.mobile());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.PLAYER);
        user = userRepository.save(user);

        Player player = new Player();
        player.setUser(user);
        player.setFullName(request.fullName().trim());
        player.setMobile(request.mobile());
        player.setDateOfBirth(request.dateOfBirth());

        player.setEmail(
                request.email() == null || request.email().isBlank()
                        ? null : request.email().trim()
        );

        player.setAddress(request.address().trim());
        player.setCity(request.city().trim());
        player.setTshirtSize(request.tshirtSize());
        player.setPlayingRole(request.playingRole());
        player.setBattingStyle(request.battingStyle());
        player.setBowlingStyle(request.bowlingStyle());
        player.setPhotoUrl(playerImage.url());
        player.setPhotoPublicId(playerImage.publicId());

        player = playerRepository.save(player);

        Payment payment = paymentService.newPendingPayment();

        // Save payment receipt details.
        payment.setPaymentProofUrl(receiptImage.url());
        payment.setPaymentProofPublicId(receiptImage.publicId());
        payment.setPaymentProofUploadedAt(Instant.now());

        Registration registration = new Registration();
        registration.setPlayer(player);
        registration.setPayment(payment);

        registration = registrationRepository.save(registration);

        registration.setRegistrationNumber(
                String.format("MS27-%04d", registration.getId())
        );

        return user;
    }

    @Transactional(readOnly = true)
    public MyRegistration getMyRegistration(Long userId) {
        Registration registration =
                registrationRepository.findByPlayerUserId(userId)
                        .orElseThrow(() ->
                                ApiException.notFound(
                                        "No registration found for this account."
                                )
                        );

        return Mappers.toMyRegistration(registration);
    }

    private ApiException duplicate() {
        return new ApiException(
                HttpStatus.CONFLICT,
                DUPLICATE_MESSAGE,
                Map.of("mobile", DUPLICATE_MESSAGE)
        );
    }
}
