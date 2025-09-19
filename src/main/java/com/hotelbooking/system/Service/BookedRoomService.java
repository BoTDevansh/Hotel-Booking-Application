package com.hotelbooking.system.Service;

import com.hotelbooking.system.Model.BookedRoom;

import java.awt.print.Book;
import java.util.List;

public interface BookedRoomService {

    List<BookedRoom> findBookingByRoomId(long roomId);

    void cancelBooking(long roomId);

    String saveBooking(long roomId, BookedRoom bookingRequest);

    BookedRoom findByBookingConfirmationCode(String BookingConfirmationCode);

    List<BookedRoom> findAllBookings();

    List<BookedRoom> findBookingByUserEmail(String email);
}
