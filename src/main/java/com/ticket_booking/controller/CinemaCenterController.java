package com.ticket_booking.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ticket_booking.dto.CinemaCenterDto;
import com.ticket_booking.dto.request.CreateCinemaCenterRequest;
import com.ticket_booking.dto.response.ApiResponseFormat;
import com.ticket_booking.dto.response.LoginResponse;
import com.ticket_booking.enums.SuccessCode;
import com.ticket_booking.service.cinema.cinema_center.CinemaCenterService;
import com.ticket_booking.utils.ResponseFactory;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/v1/center")
@RequiredArgsConstructor 
public class CinemaCenterController {
    private final CinemaCenterService cinemaCenterService;
    private final ResponseFactory responseFactory;

    @PostMapping
    public ResponseEntity<ApiResponseFormat<CinemaCenterDto>>  createCenter(@RequestBody CreateCinemaCenterRequest request){
        CinemaCenterDto newCenter = cinemaCenterService.createCinemaCenter(request);
        return responseFactory.response(SuccessCode.OK, newCenter);
    }

    @GetMapping
    public ResponseEntity<ApiResponseFormat<List<CinemaCenterDto>>> getAll(){
        List<CinemaCenterDto> centerDtos = cinemaCenterService.getAll();
        return responseFactory.response(SuccessCode.OK, centerDtos);
    }
}
