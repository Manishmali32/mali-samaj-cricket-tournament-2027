package com.malisamaj.tournament.repository;

import com.malisamaj.tournament.entity.Payment;
import com.malisamaj.tournament.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    long countByStatus(PaymentStatus status);
}
