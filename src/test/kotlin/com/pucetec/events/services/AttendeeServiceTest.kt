package com.pucetec.events.services

import com.pucetec.events.dto.AttendeeRequest
import com.pucetec.events.entities.Attendee
import com.pucetec.events.exceptions.BlankFieldException
import com.pucetec.events.repositories.AttendeeRepository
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
class AttendeeServiceTest {

    @Mock
    private lateinit var attendeeRepository: AttendeeRepository

    @InjectMocks
    private lateinit var attendeeService: AttendeeService

    private lateinit var mockAttendee: Attendee

    @BeforeEach
    fun setUp() {
        mockAttendee = Attendee(
            id = 1L,
            name = "John Doe",
            email = "john@example.com"
        )
    }

    // Test: Happy path - create attendee successfully
    @Test
    fun `createAttendee should save and return attendee when all fields are valid`() {
        // Arrange
        val request = AttendeeRequest(
            name = "John Doe",
            email = "john@example.com"
        )
        val savedAttendee = mockAttendee
        `when`(attendeeRepository.save(any(Attendee::class.java))).thenReturn(savedAttendee)

        // Act
        val result = attendeeService.createAttendee(request)

        // Assert
        assertNotNull(result)
        assertEquals(1L, result.id)
        assertEquals("John Doe", result.name)
        assertEquals("john@example.com", result.email)
        verify(attendeeRepository, times(1)).save(any(Attendee::class.java))
    }

    // Test: BlankFieldException - name is blank
    @Test
    fun `createAttendee should throw BlankFieldException when name is blank`() {
        // Arrange
        val request = AttendeeRequest(
            name = "",
            email = "john@example.com"
        )

        // Act & Assert
        assertThrows(BlankFieldException::class.java) {
            attendeeService.createAttendee(request)
        }
        verify(attendeeRepository, never()).save(any(Attendee::class.java))
    }

    // Test: BlankFieldException - name is whitespace
    @Test
    fun `createAttendee should throw BlankFieldException when name is whitespace`() {
        // Arrange
        val request = AttendeeRequest(
            name = "   ",
            email = "john@example.com"
        )

        // Act & Assert
        assertThrows(BlankFieldException::class.java) {
            attendeeService.createAttendee(request)
        }
        verify(attendeeRepository, never()).save(any(Attendee::class.java))
    }

    // Test: BlankFieldException - email is blank
    @Test
    fun `createAttendee should throw BlankFieldException when email is blank`() {
        // Arrange
        val request = AttendeeRequest(
            name = "John Doe",
            email = ""
        )

        // Act & Assert
        assertThrows(BlankFieldException::class.java) {
            attendeeService.createAttendee(request)
        }
        verify(attendeeRepository, never()).save(any(Attendee::class.java))
    }

    // Test: BlankFieldException - email is whitespace
    @Test
    fun `createAttendee should throw BlankFieldException when email is whitespace`() {
        // Arrange
        val request = AttendeeRequest(
            name = "John Doe",
            email = "   "
        )

        // Act & Assert
        assertThrows(BlankFieldException::class.java) {
            attendeeService.createAttendee(request)
        }
        verify(attendeeRepository, never()).save(any(Attendee::class.java))
    }

    // Test: getAttendeeById - attendee exists
    @Test
    fun `getAttendeeById should return attendee when it exists`() {
        // Arrange
        `when`(attendeeRepository.findById(1L)).thenReturn(Optional.of(mockAttendee))

        // Act
        val result = attendeeService.getAttendeeById(1L)

        // Assert
        assertNotNull(result)
        assertEquals(1L, result!!.id)
        assertEquals("John Doe", result.name)
        assertEquals("john@example.com", result.email)
        verify(attendeeRepository, times(1)).findById(1L)
    }

    // Test: getAttendeeById - attendee does not exist
    @Test
    fun `getAttendeeById should return null when attendee does not exist`() {
        // Arrange
        `when`(attendeeRepository.findById(999L)).thenReturn(Optional.empty())

        // Act
        val result = attendeeService.getAttendeeById(999L)

        // Assert
        assertNull(result)
        verify(attendeeRepository, times(1)).findById(999L)
    }
}
