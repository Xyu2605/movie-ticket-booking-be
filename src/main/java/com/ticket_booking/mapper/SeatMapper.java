package com.ticket_booking.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import com.ticket_booking.dto.SeatDto;
import com.ticket_booking.entity.Seat;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface SeatMapper {
    @Mapping (source = "cinemaRoom.id", target = "cinemaRoomId")
    SeatDto toDto(Seat seat);
}
