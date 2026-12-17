package com.example.cinema.api.repository;

import com.example.cinema.api.domain.registration.RegistrationConfirmation;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface RegistrationConfirmationRepository
        extends JpaRepository<RegistrationConfirmation, UUID> {

    Optional<RegistrationConfirmation> findByUserIdAndUsedFalse(UUID userId);

    @Modifying
    @Transactional
    void deleteByUserId(UUID userId);
}
