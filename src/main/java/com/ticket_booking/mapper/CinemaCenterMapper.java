package com.ticket_booking.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import com.ticket_booking.dto.CinemaCenterDto;
import com.ticket_booking.entity.CinemaCenter;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {
        CinemaRoomMapper.class
    },
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CinemaCenterMapper {

    CinemaCenterDto toDto(CinemaCenter cinemaCenter);
}