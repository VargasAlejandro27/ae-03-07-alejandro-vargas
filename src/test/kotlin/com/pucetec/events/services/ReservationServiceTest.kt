package com.pucetec.events.services

import com.pucetec.events.dto.ReservationRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.entities.Event
import com.pucetec.events.entities.Reservation
import com.pucetec.events.entities.ReservationStatus
import com.pucetec.events.exceptions.*
import com.pucetec.events.repositories.AttendeeRepository
import com.pucetec.events.repositories.EventRepository
import com.pucetec.events.repositories.ReservationRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentCaptor
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class ReservationServiceTest {

    @Mock
    private lateinit var reservationRepository: ReservationRepository

    @Mock
    private lateinit var attendeeRepository: AttendeeRepository

    @Mock
    private lateinit var eventRepository: EventRepository

    @InjectMocks
    private lateinit var reservationService: ReservationService

    private lateinit var mockAttendee: Attendee
    private lateinit var mockEvent: Event
    private lateinit var mockReservation: Reservation

    @BeforeEach
    fun setUp() {
        mockAttendee = Attendee(
            id = 1L,
            name = "John Doe",
            email = "john@example.com"
        )

        mockEvent = Event(
            id = 1L,
            name = "Rock Concert",
            venue = "Madison Square Garden",
            totalTickets = 1000,
            availableTickets = 1000
        )

        mockReservation = Reservation(
            id = 1L,
            attendee = mockAttendee,
            event = mockEvent,
            status = ReservationStatus.ACTIVE
        )
    }

    // Test: Happy path - create reservation successfully
    @Test
    fun `createReservation should create and return reservation when all validations pass`() {
        // Arrange
        val request = ReservationRequest(
            attendeeId = 1L,
            eventId = 1L
        )

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(mockAttendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(mockEvent))
        `when`(reservationRepository.countByAttendeeIdAndStatus(1L, ReservationStatus.ACTIVE))
            .thenReturn(0)
        `when`(reservationRepository.save(any(Reservation::class.java))).thenReturn(mockReservation)
        `when`(eventRepository.save(any(Event::class.java))).thenReturn(mockEvent)

        // Act
        val result = reservationService.createReservation(request)

        // Assert
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals(1L, result.attendeeId)
        assertEquals(1L, result.eventId)
        assertEquals(ReservationStatus.ACTIVE, result.status)
        assertEquals(999, mockEvent.availableTickets) // Verify ticket was decremented

        verify(attendeeRepository, times(1)).findById(1L)
        verify(eventRepository, times(1)).findById(1L)
        verify(reservationRepository, times(1)).countByAttendeeIdAndStatus(1L, ReservationStatus.ACTIVE)
        verify(reservationRepository, times(1)).save(any(Reservation::class.java))
        verify(eventRepository, times(1)).save(mockEvent)
    }

    // Test: AttendeeNotFoundException
    @Test
    fun `createReservation should throw AttendeeNotFoundException when attendee does not exist`() {
        // Arrange
        val request = ReservationRequest(
            attendeeId = 999L,
            eventId = 1L
        )

        `when`(attendeeRepository.findById(999L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(AttendeeNotFoundException::class.java) {
            reservationService.createReservation(request)
        }

        verify(attendeeRepository, times(1)).findById(999L)
        verify(eventRepository, never()).findById(anyLong())
        verify(reservationRepository, never()).save(any(Reservation::class.java))
    }

    // Test: EventNotFoundException
    @Test
    fun `createReservation should throw EventNotFoundException when event does not exist`() {
        // Arrange
        val request = ReservationRequest(
            attendeeId = 1L,
            eventId = 999L
        )

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(mockAttendee))
        `when`(eventRepository.findById(999L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(EventNotFoundException::class.java) {
            reservationService.createReservation(request)
        }

        verify(attendeeRepository, times(1)).findById(1L)
        verify(eventRepository, times(1)).findById(999L)
        verify(reservationRepository, never()).save(any(Reservation::class.java))
    }

    // Test: SoldOutException - no available tickets
    @Test
    fun `createReservation should throw SoldOutException when event has no available tickets`() {
        // Arrange
        val request = ReservationRequest(
            attendeeId = 1L,
            eventId = 1L
        )

        val soldOutEvent = mockEvent.copy(availableTickets = 0)
        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(mockAttendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(soldOutEvent))

        // Act & Assert
        assertThrows(SoldOutException::class.java) {
            reservationService.createReservation(request)
        }

        verify(attendeeRepository, times(1)).findById(1L)
        verify(eventRepository, times(1)).findById(1L)
        verify(reservationRepository, never()).save(any(Reservation::class.java))
    }

    // Test: ReservationLimitExceededException
    @Test
    fun `createReservation should throw ReservationLimitExceededException when attendee has 4 active reservations`() {
        // Arrange
        val request = ReservationRequest(
            attendeeId = 1L,
            eventId = 1L
        )

        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(mockAttendee))
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(mockEvent))
        `when`(reservationRepository.countByAttendeeIdAndStatus(1L, ReservationStatus.ACTIVE))
            .thenReturn(4)

        // Act & Assert
        assertThrows(ReservationLimitExceededException::class.java) {
            reservationService.createReservation(request)
        }

        verify(attendeeRepository, times(1)).findById(1L)
        verify(eventRepository, times(1)).findById(1L)
        verify(reservationRepository, times(1)).countByAttendeeIdAndStatus(1L, ReservationStatus.ACTIVE)
        verify(reservationRepository, never()).save(any(Reservation::class.java))
    }

    // Test: Happy path - cancel reservation successfully
    @Test
    fun `cancelReservation should cancel reservation and increment available tickets when reservation is active`() {
        // Arrange
        val reservationToCancel = mockReservation.copy(status = ReservationStatus.ACTIVE)
        mockEvent.availableTickets = 999 // Simulate one ticket was already taken

        `when`(reservationRepository.findById(1L)).thenReturn(Optional.of(reservationToCancel))
        `when`(reservationRepository.save(any(Reservation::class.java))).thenReturn(
            reservationToCancel.copy(status = ReservationStatus.CANCELLED)
        )
        `when`(eventRepository.save(any(Event::class.java))).thenReturn(mockEvent)

        // Act
        val result = reservationService.cancelReservation(1L)

        // Assert
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals(ReservationStatus.CANCELLED, result.status)
        assertEquals(1000, mockEvent.availableTickets) // Verify ticket was incremented

        verify(reservationRepository, times(1)).findById(1L)
        verify(reservationRepository, times(1)).save(any(Reservation::class.java))
        verify(eventRepository, times(1)).save(mockEvent)
    }

    // Test: ReservationNotFoundException
    @Test
    fun `cancelReservation should throw ReservationNotFoundException when reservation does not exist`() {
        // Arrange
        `when`(reservationRepository.findById(999L)).thenReturn(Optional.empty())

        // Act & Assert
        assertThrows(ReservationNotFoundException::class.java) {
            reservationService.cancelReservation(999L)
        }

        verify(reservationRepository, times(1)).findById(999L)
        verify(reservationRepository, never()).save(any(Reservation::class.java))
    }

    // Test: ReservationAlreadyCancelledException
    @Test
    fun `cancelReservation should throw ReservationAlreadyCancelledException when reservation is already cancelled`() {
        // Arrange
        val cancelledReservation = mockReservation.copy(status = ReservationStatus.CANCELLED)
        `when`(reservationRepository.findById(1L)).thenReturn(Optional.of(cancelledReservation))

        // Act & Assert
        assertThrows(ReservationAlreadyCancelledException::class.java) {
            reservationService.cancelReservation(1L)
        }

        verify(reservationRepository, times(1)).findById(1L)
        verify(reservationRepository, never()).save(any(Reservation::class.java))
    }

    // Test: getAllReservations
    @Test
    fun `getAllReservations should return list of reservations`() {
        // Arrange
        val reservations = listOf(mockReservation)
        `when`(reservationRepository.findAll()).thenReturn(reservations)

        // Act
        val result = reservationService.getAllReservations()

        // Assert
        assertEquals(1, result.size)
        assertEquals(1L, result[0].id)
        assertEquals(ReservationStatus.ACTIVE, result[0].status)
        verify(reservationRepository, times(1)).findAll()
    }

    // Test: getReservationById - exists
    @Test
    fun `getReservationById should return reservation when it exists`() {
        // Arrange
        `when`(reservationRepository.findById(1L)).thenReturn(Optional.of(mockReservation))

        // Act
        val result = reservationService.getReservationById(1L)

        // Assert
        assertNotNull(result)
        assertEquals(1L, result!!.id)
        assertEquals(ReservationStatus.ACTIVE, result.status)
        verify(reservationRepository, times(1)).findById(1L)
    }

    // Test: getReservationById - does not exist
    @Test
    fun `getReservationById should return null when reservation does not exist`() {
        // Arrange
        `when`(reservationRepository.findById(999L)).thenReturn(Optional.empty())

        // Act
        val result = reservationService.getReservationById(999L)

        // Assert
        assertNull(result)
        verify(reservationRepository, times(1)).findById(999L)
    }
}
