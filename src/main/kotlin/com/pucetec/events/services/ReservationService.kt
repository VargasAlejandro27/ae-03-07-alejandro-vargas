package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.entities.Reservation
import com.pucetec.events.entities.ReservationStatus
import com.pucetec.events.exceptions.*
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
open class ReservationService(
    private val reservationRepository: ReservationRepository,
    private val attendeeRepository: AttendeeRepository,
    private val eventRepository: EventRepository
) {

    @Transactional
    fun createReservation(request: ReservationRequest): ReservationResponse {
        // Validate attendee exists
        val attendee = attendeeRepository.findById(request.attendeeId)
            .orElseThrow { AttendeeNotFoundException("Attendee with ID ${request.attendeeId} not found") }

        // Validate event exists
        val event = eventRepository.findById(request.eventId)
            .orElseThrow { EventNotFoundException("Event with ID ${request.eventId} not found") }

        // Validate event has available tickets
        if (event.availableTickets <= 0) {
            throw SoldOutException("Event is sold out")
        }

        // Validate attendee has not exceeded reservation limit (max 4 active reservations)
        val activeReservationCount = reservationRepository.countByAttendeeIdAndStatus(
            request.attendeeId,
            ReservationStatus.ACTIVE
        )
        if (activeReservationCount >= 4) {
            throw ReservationLimitExceededException("Attendee has reached maximum number of active reservations (4)")
        }

        // Create reservation
        val reservation = Reservation(
            attendee = attendee,
            event = event,
            status = ReservationStatus.ACTIVE
        )

        // Decrement available tickets
        event.availableTickets -= 1

        // Save reservation and updated event
        val saved = reservationRepository.save(reservation)
        eventRepository.save(event)

        return saved.toResponse()
    }

    @Transactional
    fun cancelReservation(reservationId: Long): ReservationResponse {
        // Validate reservation exists
        val reservation = reservationRepository.findById(reservationId)
            .orElseThrow { ReservationNotFoundException("Reservation with ID $reservationId not found") }

        // Validate reservation is not already cancelled
        if (reservation.status == ReservationStatus.CANCELLED) {
            throw ReservationAlreadyCancelledException("Reservation is already cancelled")
        }

        // Cancel reservation
        reservation.status = ReservationStatus.CANCELLED

        // Increment available tickets
        val event = reservation.event
        event.availableTickets += 1

        // Save reservation and updated event
        val saved = reservationRepository.save(reservation)
        eventRepository.save(event)

        return saved.toResponse()
    }

    fun getAllReservations(): List<ReservationResponse> {
        return reservationRepository.findAll().map { it.toResponse() }
    }

    fun getReservationById(id: Long): ReservationResponse? {
        return reservationRepository.findById(id).orElse(null)?.toResponse()
    }
}
