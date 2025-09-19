package com.hotelbooking.system.Controller;

import com.hotelbooking.system.Exception.InternalServerException;
import com.hotelbooking.system.Exception.PhotoRetrievalException;
import com.hotelbooking.system.Model.BookedRoom;
import com.hotelbooking.system.Model.Room;
import com.hotelbooking.system.Response.BookingResponse;
import com.hotelbooking.system.Response.RoomResponse;
import com.hotelbooking.system.Service.BookedRoomService;
import com.hotelbooking.system.Service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Blob;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rooms")
public class RoomController {

    private final RoomService roomService;
    private final BookedRoomService bookedRoomService;

    @PostMapping("/add/newRoom")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<RoomResponse> addNewRoom(@RequestParam("photo")MultipartFile photo,
                                                   @RequestParam("roomType") String roomType,
                                                   @RequestParam("roomPrice")BigDecimal roomPrice) throws IOException, SQLException{

        Room newRoom = roomService.addNewRoom(photo,roomType,roomPrice);
        RoomResponse roomResponse = new RoomResponse(newRoom.getId(),newRoom.getRoomType(),newRoom.getRoomPrice());
        return ResponseEntity.ok(roomResponse);
    }

    @GetMapping("/room/types")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<String> getAllRoomTypes(){
        return roomService.getAllRoomTypes();
    }

    @GetMapping("/all/rooms")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<RoomResponse>> getAllRooms(){
        List<Room> rooms = roomService.getAllRooms();
        List<RoomResponse> roomResponses = new ArrayList<>();
        for(Room room : rooms){
            RoomResponse roomResponse = getRoomResponse(room);
            roomResponses.add(roomResponse);
        }
        return ResponseEntity.ok(roomResponses);
    }

    @DeleteMapping("/delete/room/{roomId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteRoom(@PathVariable("roomId") long roomId){
        roomService.deleteRoom(roomId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/update/{roomId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<RoomResponse> updateRoom(@PathVariable long roomId,
                                                   @RequestParam(required = false) String roomType,
                                                   @RequestParam(required = false) BigDecimal roomPrice,
                                                   @RequestParam(required = false) MultipartFile photo) throws SQLException, IOException, InternalServerException {
        byte[] roomPhoto = photo!=null && !photo.isEmpty() ?
                photo.getBytes() : roomService.getPhotoByRoomId(roomId);
        Blob photoBlob = roomPhoto!=null && roomPhoto.length>0 ? new SerialBlob(roomPhoto) : null;
        Room room = roomService.updateRoom(roomId,roomType,roomPrice,roomPhoto);
        room.setPhoto(photoBlob);
        RoomResponse response = getRoomResponse(room);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/room/{roomId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<RoomResponse> getRoomById(@PathVariable("roomId") long roomId){
        Room room = roomService.getRoomById(roomId);
        RoomResponse roomResponse = getRoomResponse(room);
        return ResponseEntity.ok(roomResponse);
    }

    @GetMapping("/available-rooms")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<RoomResponse>> getAvailableRooms(
                                                                @RequestParam("checkInDate")
                                                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
                                                                @RequestParam("checkOutDate")
                                                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate,
                                                                @RequestParam("roomType") String roomType){
        List<Room> availableRooms = roomService.getAvailableRooms(checkInDate,checkOutDate,roomType);
        List<RoomResponse> responses = new ArrayList<>();
        for (Room room : availableRooms){
            RoomResponse roomResponse = getRoomResponse(room);
            responses.add(roomResponse);
        }
        if (!responses.isEmpty()) return ResponseEntity.ok(responses);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/availableBookings/{roomId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<BookingResponse>> getAllBookingsByRoomId(@PathVariable long roomId){
        List<BookedRoom> roomBookings = bookedRoomService.findBookingByRoomId(roomId);
        List<BookingResponse> responses = new ArrayList<>();
        for (BookedRoom bookedRoom : roomBookings){
            BookingResponse response = getBookingResponse(bookedRoom);
            responses.add(response);
        }
        if (!responses.isEmpty()) return ResponseEntity.ok(responses);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/getPhoto/{roomId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<byte[]> getRoomPhoto(@PathVariable("roomId") long roomId){
        try {
            byte[] photo = roomService.getPhotoByRoomId(roomId);

            if (photo==null){
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(photo);
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private BookingResponse getBookingResponse(BookedRoom bookedRoom){
        Room room = bookedRoom.getRoom();
        RoomResponse response = getRoomResponse(room);
        return new BookingResponse(bookedRoom.getId(),
                bookedRoom.getCheckInDate(),
                bookedRoom.getCheckOutDate(),
                bookedRoom.getGuestName(),
                bookedRoom.getGuestEmail(),
                bookedRoom.getNoOfAdults(),
                bookedRoom.getNoOfChildren(),
                bookedRoom.getTotalNoOfGuests(),
                bookedRoom.getBookingConfirmationCode(),response);
    }

    private RoomResponse getRoomResponse(Room room){
        byte[] photoBytes = null;
        Blob photoBlob = room.getPhoto();
        if (photoBlob!=null) {
            try {
                photoBytes = photoBlob.getBytes(1, (int) photoBlob.length());
            } catch (SQLException e) {
                throw new PhotoRetrievalException("Error retrieving photo");
            }
        }
        return new RoomResponse(room.getId(),room.getRoomType(),room.getRoomPrice(),room.isBooked(),photoBytes);
    }
}
