package com.pucetec.events.controllers

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.dto.ReservationResponse
import com.pucetec.events.services.ReservationService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/reservations")
class ReservationController(
    private val reservationService: ReservationService
) {

    @GetMapping
    fun getAllReservations(): ResponseEntity<List<ReservationResponse>> {
        val reservations = reservationService.getAllReservations()
        return ResponseEntity.ok(reservations)
    }

    @GetMapping("/{id}")
    fun getReservationById(@PathVariable id: Long): ResponseEntity<ReservationResponse> {
        val reservation = reservationService.getReservationById(id)
        return if (reservation != null) {
            ResponseEntity.ok(reservation)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PostMapping
    fun createReservation(@RequestBody request: ReservationRequest): ResponseEntity<ReservationResponse> {
        val reservation = reservationService.createReservation(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation)
    }

    @PutMapping("/{id}/cancel")
    fun cancelReservation(@PathVariable id: Long): ResponseEntity<ReservationResponse> {
        val reservation = reservationService.cancelReservation(id)
        return ResponseEntity.ok(reservation)
    }
}
