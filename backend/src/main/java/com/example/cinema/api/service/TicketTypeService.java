package com.example.cinema.api.service;

import com.example.cinema.api.domain.ticket.TicketType;
import com.example.cinema.api.domain.ticket.exception.TicketTypeNotFoundException;
import com.example.cinema.api.repository.TicketTypeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketTypeService {

    private final TicketTypeRepository ticketTypeRepository;

    public TicketTypeService(TicketTypeRepository ticketTypeRepository) {
        this.ticketTypeRepository = ticketTypeRepository;
    }

    @Transactional(readOnly = true)
    public List<TicketType> findAll() {
        return ticketTypeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public TicketType findByIdOrThrow(Long id) {
        return ticketTypeRepository
                .findById(id)
                .orElseThrow(
                        () ->
                                new TicketTypeNotFoundException(
                                        "Tipo de ingresso não encontrado: " + id));
    }
}
