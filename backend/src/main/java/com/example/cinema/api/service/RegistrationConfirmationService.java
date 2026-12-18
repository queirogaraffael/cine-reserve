package com.example.cinema.api.service;

import com.example.cinema.api.domain.registration.RegistrationConfirmation;
import com.example.cinema.api.domain.registration.exception.ConfirmationNotFoundException;
import com.example.cinema.api.repository.RegistrationConfirmationRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationConfirmationService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RegistrationConfirmationRepository confirmationRepository;

    public RegistrationConfirmationService(
            RegistrationConfirmationRepository confirmationRepository) {
        this.confirmationRepository = confirmationRepository;
    }

    @Transactional
    public String generateCode(UUID userId) {
        confirmationRepository.deleteByUserId(userId);

        int number = SECURE_RANDOM.nextInt(1000000);
        String code = String.format("%06d", number);

        RegistrationConfirmation confirmation =
                new RegistrationConfirmation(userId, code, LocalDateTime.now().plusMinutes(15));
        confirmationRepository.save(confirmation);

        return code;
    }

    @Transactional(readOnly = true)
    public RegistrationConfirmation findUnusedByUserIdOrThrow(UUID userId) {
        return confirmationRepository
                .findByUserIdAndUsedFalse(userId)
                .orElseThrow(
                        () ->
                                new ConfirmationNotFoundException(
                                        "Confirmação não encontrada para o usuário."));
    }

    @Transactional
    public RegistrationConfirmation save(RegistrationConfirmation confirmation) {
        return confirmationRepository.save(confirmation);
    }
}
