package com.hotelbooking.system.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {

    private Long bookingId;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;

    private String guestName;

    private String guestEmail;

    private int noOfAdults;

    private int noOfChildren;

    private int totalNoOfGuests;

    private String confirmationCode;

    private RoomResponse roomResponse;

    public BookingResponse(Long bookingId, LocalDate checkInDate, LocalDate checkOutDate, String confirmationCode){
        this.bookingId = bookingId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.confirmationCode = confirmationCode;
    }

}
