package com.hotelbooking.system.Repository;

import com.hotelbooking.system.Model.BookedRoom;
import com.hotelbooking.system.Model.Room;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface BookedRoomRepository extends ListCrudRepository<BookedRoom, Long> {

    BookedRoom findByBookingConfirmationCode(String bookingConfirmationCode);

    List<BookedRoom> findBookingByRoomId(Long roomId);

    List<BookedRoom> findByGuestEmail(String email);
}
