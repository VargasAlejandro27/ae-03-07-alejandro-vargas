package com.pucetec.events.exceptions

open class DomainException(
    message: String,
    val source: String = "unknown"
) : Exception(message)

class BlankFieldException(message: String = "One or more required fields are blank", source: String = "validation") 
    : DomainException(message, source)

class InvalidCapacityException(message: String = "Total tickets must be greater than 0", source: String = "validation") 
    : DomainException(message, source)

class AttendeeNotFoundException(message: String = "Attendee not found", source: String = "attendee") 
    : DomainException(message, source)

class EventNotFoundException(message: String = "Event not found", source: String = "event") 
    : DomainException(message, source)

class ReservationNotFoundException(message: String = "Reservation not found", source: String = "reservation") 
    : DomainException(message, source)

class SoldOutException(message: String = "Event is sold out", source: String = "event") 
    : DomainException(message, source)

class ReservationLimitExceededException(message: String = "Attendee has reached maximum number of active reservations (4)", source: String = "reservation") 
    : DomainException(message, source)

class ReservationAlreadyCancelledException(message: String = "Reservation is already cancelled", source: String = "reservation") 
    : DomainException(message, source)
