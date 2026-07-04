package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.dto.EventResponse
import com.pucetec.events.entities.Event
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.exceptions.InvalidCapacityException
import com.pucetec.events.mappers.toEntity
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.EventRepository
import org.springframework.stereotype.Service

@Service
open class EventService(
    private val eventRepository: EventRepository
) {

    fun getAllEvents(): List<EventResponse> {
        return eventRepository.findAll().map { it.toResponse() }
    }

    fun getEventById(id: Long): EventResponse? {
        return eventRepository.findById(id).orElse(null)?.toResponse()
    }

    fun createEvent(request: EventRequest): EventResponse {
        // Validate name is not blank
        if (request.name.isBlank()) {
            throw BlankFieldException("Event name cannot be blank")
        }

        // Validate venue is not blank
        if (request.venue.isBlank()) {
            throw BlankFieldException("Event venue cannot be blank")
        }

        // Validate totalTickets > 0
        if (request.totalTickets < 1) {
            throw InvalidCapacityException("Total tickets must be at least 1")
        }

        val event = request.toEntity()
        val saved = eventRepository.save(event)
        return saved.toResponse()
    }
}
