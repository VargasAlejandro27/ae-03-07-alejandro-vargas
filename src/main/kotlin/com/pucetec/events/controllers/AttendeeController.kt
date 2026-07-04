package com.pucetec.events.controllers

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.dto.AttendeeResponse
import com.pucetec.events.services.AttendeeService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/attendees")
class AttendeeController(
    private val attendeeService: AttendeeService
) {

    @PostMapping
    fun createAttendee(@RequestBody request: AttendeeRequest): ResponseEntity<AttendeeResponse> {
        val attendee = attendeeService.createAttendee(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(attendee)
    }

    @GetMapping("/{id}")
    fun getAttendeeById(@PathVariable id: Long): ResponseEntity<AttendeeResponse> {
        val attendee = attendeeService.getAttendeeById(id)
        return if (attendee != null) {
            ResponseEntity.ok(attendee)
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
