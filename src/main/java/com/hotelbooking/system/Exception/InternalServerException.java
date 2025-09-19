package com.hotelbooking.system.Exception;

public class InternalServerException extends RuntimeException{
    public InternalServerException(String errorUpdatingRoom){
        super(errorUpdatingRoom);
    }
    public InternalServerException(String errorUpdatingRoom, Throwable cause){
        super(errorUpdatingRoom,cause);
    }
}
