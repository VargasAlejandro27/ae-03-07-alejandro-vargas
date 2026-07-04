package com.pucetec.events.services

import com.pucetec.events.dto.EventRequest
import com.pucetec.events.dto.EventResponse
import com.pucetec.events.entities.Event
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.exceptions.InvalidCapacityException
import com.pucetec.events.repositories.EventRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class EventServiceTest {

    @Mock
    private lateinit var eventRepository: EventRepository

    @InjectMocks
    private lateinit var eventService: EventService

    private lateinit var mockEvent: Event

    @BeforeEach
    fun setUp() {
        mockEvent = Event(
            id = 1L,
            name = "Rock Concert",
            venue = "Madison Square Garden",
            totalTickets = 1000,
            availableTickets = 1000
        )
    }

    // Test: Happy path - create event successfully
    @Test
    fun `createEvent should save and return event when all fields are valid`() {
        // Arrange
        val request = EventRequest(
            name = "Rock Concert",
            venue = "Madison Square Garden",
            totalTickets = 1000
        )
        val savedEvent = mockEvent
        `when`(eventRepository.save(any(Event::class.java))).thenReturn(savedEvent)

        // Act
        val result = eventService.createEvent(request)

        // Assert
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("Rock Concert", result.name)
        assertEquals("Madison Square Garden", result.venue)
        assertEquals(1000, result.totalTickets)
        assertEquals(1000, result.availableTickets)
        verify(eventRepository, times(1)).save(any(Event::class.java))
    }

    // Test: BlankFieldException - name is blank
    @Test
    fun `createEvent should throw BlankFieldException when name is blank`() {
        // Arrange
        val request = EventRequest(
            name = "",
            venue = "Madison Square Garden",
            totalTickets = 1000
        )

        // Act & Assert
        assertThrows(BlankFieldException::class.java) {
            eventService.createEvent(request)
        }
        verify(eventRepository, never()).save(any(Event::class.java))
    }

    // Test: BlankFieldException - name is whitespace
    @Test
    fun `createEvent should throw BlankFieldException when name is whitespace`() {
        // Arrange
        val request = EventRequest(
            name = "   ",
            venue = "Madison Square Garden",
            totalTickets = 1000
        )

        // Act & Assert
        assertThrows(BlankFieldException::class.java) {
            eventService.createEvent(request)
        }
        verify(eventRepository, never()).save(any(Event::class.java))
    }

    // Test: BlankFieldException - venue is blank
    @Test
    fun `createEvent should throw BlankFieldException when venue is blank`() {
        // Arrange
        val request = EventRequest(
            name = "Rock Concert",
            venue = "",
            totalTickets = 1000
        )

        // Act & Assert
        assertThrows(BlankFieldException::class.java) {
            eventService.createEvent(request)
        }
        verify(eventRepository, never()).save(any(Event::class.java))
    }

    // Test: BlankFieldException - venue is whitespace
    @Test
    fun `createEvent should throw BlankFieldException when venue is whitespace`() {
        // Arrange
        val request = EventRequest(
            name = "Rock Concert",
            venue = "   ",
            totalTickets = 1000
        )

        // Act & Assert
        assertThrows(BlankFieldException::class.java) {
            eventService.createEvent(request)
        }
        verify(eventRepository, never()).save(any(Event::class.java))
    }

    // Test: InvalidCapacityException - totalTickets is 0
    @Test
    fun `createEvent should throw InvalidCapacityException when totalTickets is 0`() {
        // Arrange
        val request = EventRequest(
            name = "Rock Concert",
            venue = "Madison Square Garden",
            totalTickets = 0
        )

        // Act & Assert
        assertThrows(InvalidCapacityException::class.java) {
            eventService.createEvent(request)
        }
        verify(eventRepository, never()).save(any(Event::class.java))
    }

    // Test: InvalidCapacityException - totalTickets is negative
    @Test
    fun `createEvent should throw InvalidCapacityException when totalTickets is negative`() {
        // Arrange
        val request = EventRequest(
            name = "Rock Concert",
            venue = "Madison Square Garden",
            totalTickets = -5
        )

        // Act & Assert
        assertThrows(InvalidCapacityException::class.java) {
            eventService.createEvent(request)
        }
        verify(eventRepository, never()).save(any(Event::class.java))
    }

    // Test: getAllEvents
    @Test
    fun `getAllEvents should return list of events`() {
        // Arrange
        val events = listOf(mockEvent, mockEvent.copy(id = 2L, name = "Jazz Festival"))
        `when`(eventRepository.findAll()).thenReturn(events)

        // Act
        val result = eventService.getAllEvents()

        // Assert
        assertEquals(2, result.size)
        assertEquals("Rock Concert", result[0].name)
        assertEquals("Jazz Festival", result[1].name)
        verify(eventRepository, times(1)).findAll()
    }

    // Test: getEventById - event exists
    @Test
    fun `getEventById should return event when it exists`() {
        // Arrange
        `when`(eventRepository.findById(1L)).thenReturn(Optional.of(mockEvent))

        // Act
        val result = eventService.getEventById(1L)

        // Assert
        assertNotNull(result)
        assertEquals(1L, result!!.id)
        assertEquals("Rock Concert", result.name)
        verify(eventRepository, times(1)).findById(1L)
    }

    // Test: getEventById - event does not exist
    @Test
    fun `getEventById should return null when event does not exist`() {
        // Arrange
        `when`(eventRepository.findById(999L)).thenReturn(Optional.empty())

        // Act
        val result = eventService.getEventById(999L)

        // Assert
        assertNull(result)
        verify(eventRepository, times(1)).findById(999L)
    }
}
