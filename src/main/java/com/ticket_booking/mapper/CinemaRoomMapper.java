package com.ticket_booking.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import com.ticket_booking.dto.CinemaRoomDto;
import com.ticket_booking.entity.CinemaRoom;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CinemaRoomMapper {

    @Mapping(source = "cinemaCenter.id", target = "cinemaCenterId")
    CinemaRoomDto toDto(CinemaRoom cinemaRoom);
}