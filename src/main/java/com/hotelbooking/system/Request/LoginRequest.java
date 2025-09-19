package com.hotelbooking.system.Request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {
    @Email
    String email;
    @Size(min = 8, max = 20)
    String password;
}
