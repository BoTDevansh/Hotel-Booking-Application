package com.hotelbooking.system.Repository;

import com.hotelbooking.system.Model.BookedRoom;
import com.hotelbooking.system.Model.Room;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;

import java.time.LocalDate;
import java.util.List;

public interface BookedRoomRepository extends ListCrudRepository<BookedRoom, Long> {

    BookedRoom findByBookingConfirmationCode(String bookingConfirmationCode);

    List<BookedRoom> findBookingByRoomId(Long roomId);

    List<BookedRoom> findByGuestEmail(String email);

    @Query("""
           SELECT COUNT(br) = 0
           FROM BookedRoom br
           WHERE br.room.id = :roomId
           AND br.checkOutDate> :checkInDate
           AND br.checkInDate< :checkOutDate
           """)
    boolean isRoomAvailable(@Param("roomId")Long roomId, @Param("checkInDate")LocalDate checkInDate,@Param("checkOutDate") LocalDate checkOutDate);
}
