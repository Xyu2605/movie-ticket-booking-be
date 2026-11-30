package com.ticket_booking.service.cinema.cinema_center;

import com.ticket_booking.dto.CinemaCenterDto;
import com.ticket_booking.dto.request.CreateCinemaCenterRequest;
import com.ticket_booking.entity.CinemaCenter;

public interface CinemaCenterService {
    CinemaCenter getCinemaCennterEntityById(Long id);

    CinemaCenterDto createCinemaCenter(CreateCinemaCenterRequest request);
}
