package com.pucetec.events.services

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.dto.AttendeeResponse
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.mappers.toEntity
import com.pucetec.events.mappers.toResponse
import com.pucetec.events.repositories.AttendeeRepository
import org.springframework.stereotype.Service

@Service
open class AttendeeService(
    private val attendeeRepository: AttendeeRepository
) {

    fun createAttendee(request: AttendeeRequest): AttendeeResponse {
        // Validate name is not blank
        if (request.name.isBlank()) {
            throw BlankFieldException("Attendee name cannot be blank")
        }

        // Validate email is not blank
        if (request.email.isBlank()) {
            throw BlankFieldException("Attendee email cannot be blank")
        }

        val attendee = request.toEntity()
        val saved = attendeeRepository.save(attendee)
        return saved.toResponse()
    }

    fun getAttendeeById(id: Long): AttendeeResponse? {
        return attendeeRepository.findById(id).orElse(null)?.toResponse()
    }
}
