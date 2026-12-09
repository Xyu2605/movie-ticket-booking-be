package com.ticket_booking.dto.request;

import com.ticket_booking.enums.SeatType;

public record CreateNewSeatRequest(
    String rowLabel,
    Integer seatNumber,
    Integer columnPosition,
    SeatType seatType
) {
    
}
