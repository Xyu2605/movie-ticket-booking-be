package com.ticket_booking.service.cinema.cinema_center;

import java.util.List;

import com.ticket_booking.dto.CinemaCenterDto;
import com.ticket_booking.dto.request.CreateCinemaCenterRequest;
import com.ticket_booking.dto.request.UpdateCinemaCenterRequest;
import com.ticket_booking.entity.CinemaCenter;

public interface CinemaCenterService {
    CinemaCenter getCinemaCenterEntityById(Long centerId);
    CinemaCenterDto getCinemaCenterDtoById(Long centerId);
    List<CinemaCenterDto> getAll();
    CinemaCenterDto createCinemaCenter(CreateCinemaCenterRequest request);
    void delete(Long centerId);
    void updateCinemaCenter(Long centerId, UpdateCinemaCenterRequest request);
}
