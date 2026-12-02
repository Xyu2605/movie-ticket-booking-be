package com.ticket_booking.service.show_time_seat;

import org.springframework.stereotype.Service;

import com.ticket_booking.repository.ShowtimeSeatRepository;
import com.ticket_booking.service.showtime.ShowtimeService;
import com.ticket_booking.service.user.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShowtimeSeatHoldServiceImpl implements ShowtimeSeatHoldService{
    private final ShowtimeSeatRepository showtimeSeatRepository;
    private final UserService userService;
    private final ShowtimeService showtimeService;

    
}
