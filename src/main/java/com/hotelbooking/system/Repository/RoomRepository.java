package com.hotelbooking.system.Repository;

import com.hotelbooking.system.Model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room,Long> {

    @Query("SELECT DISTINCT r.roomType FROM Room r")
    List<String> findDistinctRoomTypes();


    @Query("SELECT r FROM Room r " +
            "WHERE r.roomType LIKE CONCAT('%', :roomType, '%' ) " +
            " AND r.id NOT IN "+
            " (SELECT br.room.id FROM BookedRoom br "+
            " WHERE br.checkOutDate>=:checkInDate " +
                    " AND br.checkInDate<=:checkOutDate)")
    List<Room> findAvailableRooms(@Param("checkInDate") LocalDate checkInDate,
                                  @Param("checkOutDate") LocalDate checkOutDate,
                                  @Param("roomType") String roomType);
}
