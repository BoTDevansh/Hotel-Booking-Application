package com.hotelbooking.system.Service;

import com.hotelbooking.system.Model.User;

import java.util.List;

public interface UserService {

    User registerUser(User user);

    List<User> getAllUsers();

    void deleteUser(String email);

    User getUser(String email);

    void deleteUserById(Long id);
}
