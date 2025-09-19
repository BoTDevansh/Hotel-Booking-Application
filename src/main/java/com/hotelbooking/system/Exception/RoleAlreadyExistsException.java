package com.hotelbooking.system.Exception;

import org.springframework.web.filter.OncePerRequestFilter;

public class RoleAlreadyExistsException extends RuntimeException{
    public RoleAlreadyExistsException(String message){
        super(message);
    }
}
