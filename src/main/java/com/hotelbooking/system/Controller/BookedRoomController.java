package com.hotelbooking.system.Controller;

import com.hotelbooking.system.Exception.InvalidBookingException;
import com.hotelbooking.system.Exception.ResourceNotFoundException;
import com.hotelbooking.system.Model.BookedRoom;
import com.hotelbooking.system.Model.Room;
import com.hotelbooking.system.Response.BookingResponse;
import com.hotelbooking.system.Response.RoomResponse;
import com.hotelbooking.system.Service.BookedRoomService;
import com.hotelbooking.system.Service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/booking")
public class BookedRoomController {

    private final BookedRoomService bookedRoomService;
    private final RoomService roomService;

    @GetMapping("/all-bookings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<BookingResponse>> getAllBookings(){
        List<BookingResponse> bookingResponses = new ArrayList<>();
        List<BookedRoom> bookings = bookedRoomService.findAllBookings();
        for (BookedRoom bookedRoom : bookings){
            BookingResponse bookingResponse = getBookingResponse(bookedRoom);
            bookingResponses.add(bookingResponse);
        }
        return ResponseEntity.ok(bookingResponses);
    }

    @GetMapping("/confirmation/{confirmationCode}")
    public ResponseEntity<?> getBookingByConfirmationCode(@PathVariable String confirmationCode){
        try {
            BookedRoom booking = bookedRoomService.findByBookingConfirmationCode(confirmationCode);
            BookingResponse bookingResponse = getBookingResponse(booking);
            return ResponseEntity.ok(bookingResponse);
        }
        catch (ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/user/{email}/bookings")
    public ResponseEntity<List<BookingResponse>> getBookingsByEmail(@PathVariable String email){
        List<BookedRoom> bookings = bookedRoomService.findBookingByUserEmail(email);
        List<BookingResponse> bookingResponses = new ArrayList<>();
        for (BookedRoom bookedRoom : bookings){
            BookingResponse bookingResponse = getBookingResponse(bookedRoom);
            bookingResponses.add(bookingResponse);
        }
        return ResponseEntity.ok(bookingResponses);
    }

    @PostMapping("/room/{roomId}/booking")
    public ResponseEntity<?> saveBooking(@PathVariable Long roomId, @RequestBody BookedRoom bookingRequest){
        try {
            String confirmationCode = bookedRoomService.saveBooking(roomId,bookingRequest);
            return ResponseEntity.ok("Your Booking Has Been Confirmed with confirmation code : "
                    + confirmationCode);
        }
        catch (InvalidBookingException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/booking/{confirmationCode}/delete")
    public void cancelBooking(@PathVariable String confirmationCode, Authentication authentication){
        bookedRoomService.cancelBooking(confirmationCode,authentication);
    }

    private BookingResponse getBookingResponse(BookedRoom booking){
        Room room = roomService.getRoomById(booking.getRoom().getId());
        RoomResponse roomResponse = new RoomResponse(room.getId(), room.getRoomType(), room.getRoomPrice());
        return new BookingResponse(booking.getId(),booking.getCheckInDate(),booking.getCheckOutDate()
                ,booking.getGuestName(),
                booking.getGuestEmail(),
                booking.getNoOfAdults(),
                booking.getNoOfChildren(),
                booking.getTotalNoOfGuests(),
                booking.getBookingConfirmationCode(), roomResponse);
    }

}
