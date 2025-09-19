package com.hotelbooking.system.Service;

import com.hotelbooking.system.Exception.InternalServerException;
import com.hotelbooking.system.Exception.ResourceNotFoundException;
import com.hotelbooking.system.Model.Room;
import com.hotelbooking.system.Repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Blob;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@Service
public class RoomServiceImp implements RoomService {

    private final RoomRepository roomRepository;

    @Override
    @Transactional
    public Room addNewRoom(MultipartFile photo, String roomType, BigDecimal roomPrice){
        Room room = new Room();
        room.setRoomType(roomType);
        room.setRoomPrice(roomPrice);
        if (!photo.isEmpty()){
            try {
                byte[] photoBytes = photo.getBytes();
                Blob photoBlob = new SerialBlob(photoBytes);
                room.setPhoto(photoBlob);
            }
            catch (IOException | SQLException e){
                throw new InternalServerException("Error Saving Room with photo",e);
            }
        }
        return roomRepository.save(room);
    }

    @Override
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    public List<String> getAllRoomTypes() {
        return roomRepository.findDistinctRoomTypes();
    }

    @Override
    public byte[] getPhotoByRoomId(Long roomId) throws SQLException {
        Room room = roomRepository.findById(roomId).orElseThrow(
                ()->new ResourceNotFoundException("Room with id : "+ roomId+" doesn't exists"));
        Blob photoBlob = room.getPhoto();
        if (photoBlob != null){
            return photoBlob.getBytes(1,(int) photoBlob.length());
        }
        return new byte[0];
    }

    @Override
    @Transactional
    public void deleteRoom(Long roomId) {
        if (!roomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Room with id : "+roomId+" doesn't exists");
        }
        roomRepository.deleteById(roomId);
    }

    @Override
    @Transactional
    public Room updateRoom(Long roomId, String roomType, BigDecimal roomPrice, byte[] photoBytes) throws InternalServerException {
        Room room = roomRepository.findById(roomId).orElseThrow(
                () -> new ResourceNotFoundException("Room with Id : "+ roomId+" doesn't exists"));
        if (roomType!=null && !roomType.isBlank()) room.setRoomType(roomType);
        if(roomPrice!=null && roomPrice.compareTo(BigDecimal.ZERO)>0) room.setRoomPrice(roomPrice);
        if (photoBytes!=null && photoBytes.length>0) {
            try {
                Blob roomBlob = new SerialBlob(photoBytes);
                room.setPhoto(roomBlob);
            } catch (SQLException e) {
                throw new InternalServerException("Error updating this room");
            }
        }
        return room;
    }

    @Override
    public Room getRoomById(Long Id) {
        return roomRepository.findById(Id).orElseThrow(()->new ResourceNotFoundException("Room doesn't exists"));
    }

    @Override
    public List<Room> getAvailableRooms(LocalDate checkInDate, LocalDate checkOutDate, String roomType) {
        return roomRepository.findAvailableRooms(checkInDate,checkOutDate,roomType);
    }
}
