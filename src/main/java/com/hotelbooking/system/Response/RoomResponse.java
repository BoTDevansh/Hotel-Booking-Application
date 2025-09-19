package com.hotelbooking.system.Response;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Base64;
import java.util.List;

@Data
@NoArgsConstructor
public class RoomResponse {

    private long id;

    private String roomType;

    private BigDecimal roomPrice;

    private String photoBase64;

    private boolean isBooked = false;

    private List<BookingResponse> bookings;

    public RoomResponse(long id, String roomType, BigDecimal roomPrice) {
        this.id = id;
        this.roomType = roomType;
        this.roomPrice = roomPrice;
    }

    public RoomResponse(long id, String roomType, BigDecimal roomPrice, boolean isBooked, byte[] photoBytes) {
        this.id =id;
        this.roomType = roomType;
        this.roomPrice = roomPrice;
        this.isBooked = isBooked;
        this.photoBase64 = photoBytes!=null ? Base64.getEncoder().encodeToString(photoBytes) : null;
    }

}
