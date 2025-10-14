package com.hotelbooking.system.Service;

import com.hotelbooking.system.Model.BookedRoom;
import org.springframework.security.core.Authentication;

import java.awt.print.Book;
import java.util.List;

public interface BookedRoomService {

    List<BookedRoom> findBookingByRoomId(long roomId);

    void cancelBooking(String confirmationCode, Authentication authentication);

    String saveBooking(long roomId, BookedRoom bookingRequest);

    BookedRoom findByBookingConfirmationCode(String BookingConfirmationCode);

    List<BookedRoom> findAllBookings();

    List<BookedRoom> findBookingByUserEmail(String email);
}
