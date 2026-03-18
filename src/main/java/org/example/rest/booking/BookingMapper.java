package org.example.rest.booking;

import org.example.rest.roomType.RoomType;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class BookingMapper {

    public Booking toEntity(BookingRequestDto dto, RoomType roomType) {
        Booking booking = new Booking();
        booking.setUserId(dto.getUserId());
        booking.setRoomType(roomType);
        booking.setCheckInDate(dto.getCheckInDate());
        booking.setCheckOutDate(dto.getCheckOutDate());
        booking.setNumberOfGuests(dto.getNumberOfGuests());
        booking.setTotalPrice(dto.getTotalPrice());
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);
        // cancellation policy is copied in BookingServiceImpl.create() after validation
        return booking;
    }

    public BookingResponseDto toResponseDto(Booking booking) {
        BookingResponseDto dto = new BookingResponseDto();
        dto.setId(booking.getId());
        dto.setUserId(booking.getUserId());

        // room type info
        dto.setRoomTypeId(booking.getRoomType().getId());
        dto.setRoomTypeName(booking.getRoomType().getName());

        // hotel info — via roomType
        dto.setHotelId(booking.getRoomType().getHotel().getId());
        dto.setHotelName(booking.getRoomType().getHotel().getName());

        dto.setCheckInDate(booking.getCheckInDate());
        dto.setCheckOutDate(booking.getCheckOutDate());
        dto.setNumberOfGuests(booking.getNumberOfGuests());
        dto.setBookingDate(booking.getBookingDate());
        dto.setStatus(booking.getStatus());
        dto.setTotalPrice(booking.getTotalPrice());

        dto.setCancellationPolicyName(booking.getCancellationPolicyName());
        dto.setCancellationPolicyDisplayName(
                booking.getCancellationPolicyName() != null
                        ? booking.getCancellationPolicyName().getDisplayName()
                        : null
        );
        dto.setCancellationPolicyDescription(booking.getCancellationPolicyDescription());
        dto.setCancellationDaysBeforeCheckin(booking.getCancellationDaysBeforeCheckin());
        dto.setCancellationRefundPercentage(booking.getCancellationRefundPercentage());
        dto.setRefundAmount(booking.getRefundAmount());

        dto.setCreatedAt(booking.getCreatedAt());
        dto.setUpdatedAt(booking.getUpdatedAt());
        return dto;
    }
}