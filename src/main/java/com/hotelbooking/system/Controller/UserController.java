package com.hotelbooking.system.Controller;

import com.hotelbooking.system.Model.User;
import com.hotelbooking.system.Response.UserRequest;
import com.hotelbooking.system.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserRequest>> getAllUser(){
        List<UserRequest> users = userService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("/{email}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER') and #email == principal.username")
    public ResponseEntity<?> getUserByEmail(@PathVariable("email") String email){
        UserRequest user = userService.getUser(email);
        return new ResponseEntity<>(user,HttpStatus.OK);
    }

    @DeleteMapping("/delete/{email}") //usernameNot found exception not hit
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER') and #email == principal.username")
    public ResponseEntity<?> deleteUser(@PathVariable("email") String email){
        try {
            userService.deleteUser(email);
            return ResponseEntity.ok("User with email: " +email+  "has be deleted");
        }
        catch (UsernameNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting user with email : "+ email);
        }
    }

    @DeleteMapping("/deleteId/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUserById(@PathVariable("id") Long id){
        userService.deleteUserById(id);
        return ResponseEntity.ok("User with id "+ id+" is deleted");
    }
}
