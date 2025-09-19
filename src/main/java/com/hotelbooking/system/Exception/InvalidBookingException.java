package com.hotelbooking.system.Exception;

import org.springframework.web.filter.OncePerRequestFilter;

public class InvalidBookingException extends RuntimeException {
    public InvalidBookingException(String message){
        super(message);
    }
}
