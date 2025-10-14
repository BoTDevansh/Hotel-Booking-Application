package com.hotelbooking.system.Service;

import com.hotelbooking.system.Exception.InvalidBookingException;
import com.hotelbooking.system.Model.BookedRoom;
import com.hotelbooking.system.Model.Room;
import com.hotelbooking.system.Repository.BookedRoomRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookedRoomServiceImp implements BookedRoomService {

    private final BookedRoomRepository bookedRoomRepository;

    private final RoomService roomService;

    @Override
    public List<BookedRoom> findBookingByRoomId(long roomId) {
        return bookedRoomRepository.findBookingByRoomId(roomId);
    }

    @Override
    public void cancelBooking(String confirmationCode, Authentication authentication) {
        String userEmail = authentication.getName();
        BookedRoom bookedRoom = findByBookingConfirmationCode(confirmationCode);
        if (!bookedRoom.getGuestEmail().equals(userEmail)) {
            throw new RuntimeException("You don't have rights to cancel this booking");
        }
        if(!bookedRoom.getCheckInDate().isAfter(LocalDate.now())){
            throw new RuntimeException("Cancel window is closed");
        }
        bookedRoomRepository.delete(bookedRoom);

    }

    @Override
    public String saveBooking(long roomId, BookedRoom bookingRequest) {
        if (bookingRequest.getCheckOutDate().isBefore(bookingRequest.getCheckInDate())){
            throw new InvalidBookingException("Check-In Date must come before Check-Out Date");
        }
        Room room = roomService.getRoomById(roomId);
        if(bookedRoomRepository.isRoomAvailable(roomId,bookingRequest.getCheckInDate(),bookingRequest.getCheckOutDate())){
            bookingRequest.setBookingConfirmationCode(generateConfirmationCode());
            room.addBooking(bookingRequest);
            bookedRoomRepository.save(bookingRequest);
        }
        else {
            throw new InvalidBookingException("This room has been booked for this date");
        }
        return bookingRequest.getBookingConfirmationCode();
    }

    @Override
    public BookedRoom findByBookingConfirmationCode(String BookingConfirmationCode) {
        return bookedRoomRepository.findByBookingConfirmationCode(BookingConfirmationCode);
    }

    @Override
    public List<BookedRoom> findAllBookings() {
        return bookedRoomRepository.findAll();
    }

    @Override
    public List<BookedRoom> findBookingByUserEmail(String email) {
        return bookedRoomRepository.findByGuestEmail(email);
    }

    public String generateConfirmationCode(){
        return RandomStringUtils.randomAlphanumeric(8).toUpperCase();
    }
}
