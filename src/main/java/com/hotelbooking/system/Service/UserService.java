package com.hotelbooking.system.Service;

import com.hotelbooking.system.Model.User;
import com.hotelbooking.system.Request.SignUpRequest;
import com.hotelbooking.system.Response.UserRequest;

import java.util.List;

public interface UserService {

    UserRequest registerUser(SignUpRequest request);

    List<UserRequest> getAllUsers();

    void deleteUser(String email);

    UserRequest getUser(String email);

    void deleteUserById(Long id);
}
