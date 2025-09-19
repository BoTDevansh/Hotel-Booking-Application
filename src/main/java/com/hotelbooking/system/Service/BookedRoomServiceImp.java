package com.hotelbooking.system.Service;

import com.hotelbooking.system.Exception.InvalidBookingException;
import com.hotelbooking.system.Model.BookedRoom;
import com.hotelbooking.system.Model.Room;
import com.hotelbooking.system.Repository.BookedRoomRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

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
    public void cancelBooking(long roomId) {
        bookedRoomRepository.deleteById(roomId);
    }

    @Override
    public String saveBooking(long roomId, BookedRoom bookingRequest) {
        if (bookingRequest.getCheckOutDate().isBefore(bookingRequest.getCheckInDate())){
            throw new InvalidBookingException("Check-In Date must come before Check-Out Date");
        }
        Room room = roomService.getRoomById(roomId);
        List<BookedRoom> existingBookings = room.getBookings();
        if(roomIsAvailable(bookingRequest,existingBookings)){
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

    public boolean roomIsAvailable(BookedRoom bookingRequest, List<BookedRoom> existingBookings){
        return existingBookings.stream()
                .noneMatch(existingBooking ->
                        bookingRequest.getCheckInDate().isBefore(existingBooking.getCheckOutDate()) &&
                        bookingRequest.getCheckOutDate().isAfter(existingBooking.getCheckInDate()));
        // requestStart < existingEnd   AND   requestEnd > existingStart
    }

    public String generateConfirmationCode(){
        return RandomStringUtils.randomAlphanumeric(8).toUpperCase();
    }
}
