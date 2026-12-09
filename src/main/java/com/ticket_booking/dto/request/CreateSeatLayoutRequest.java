package com.ticket_booking.dto.request;

import java.util.List;

public record CreateSeatLayoutRequest(
    List<CreateNewSeatRequest> seats
) {
    
}
