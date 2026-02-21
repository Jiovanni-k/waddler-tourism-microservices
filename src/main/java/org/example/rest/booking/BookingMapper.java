package org.example.rest.booking;


import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class BookingMapper {

    public Booking toEntity(BookingRequestDto dto) {
        Booking booking = new Booking();
        booking.setUserId(dto.getUserId());
        booking.setReferenceId(dto.getReferenceId());
        booking.setReferenceType(dto.getReferenceType());
        booking.setNumberOfGuests(dto.getNumberOfGuests());
        booking.setTotalPrice(dto.getTotalPrice());
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);
        return booking;
    }

    public BookingResponseDto toResponseDto(Booking booking) {
        BookingResponseDto dto = new BookingResponseDto();
        dto.setId(booking.getId());
        dto.setUserId(booking.getUserId());
        dto.setReferenceId(booking.getReferenceId());
        dto.setReferenceType(booking.getReferenceType());
        dto.setNumberOfGuests(booking.getNumberOfGuests());
        dto.setBookingDate(booking.getBookingDate());
        dto.setStatus(booking.getStatus());
        dto.setTotalPrice(booking.getTotalPrice());
        dto.setCreatedAt(booking.getCreatedAt());
        dto.setUpdatedAt(booking.getUpdatedAt());
        return dto;
    }
}