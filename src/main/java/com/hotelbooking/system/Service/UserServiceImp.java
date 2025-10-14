package com.hotelbooking.system.Service;

import com.hotelbooking.system.Exception.ResourceNotFoundException;
import com.hotelbooking.system.Model.Role;
import com.hotelbooking.system.Model.User;
import com.hotelbooking.system.Repository.RoleRepository;
import com.hotelbooking.system.Repository.UserRepository;
import com.hotelbooking.system.Request.SignUpRequest;
import com.hotelbooking.system.Response.UserRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImp implements UserService{

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserRequest registerUser(SignUpRequest request) {
        if (userRepository.existsByEmail(request.email())){
            throw new IllegalArgumentException("User with email already Exists");
        }
        User newUser = new User();
        newUser.setFirstName(request.firstName());
        newUser.setLastName(request.lastName());
        newUser.setEmail(request.email());
        newUser.setPassword(passwordEncoder.encode(request.password()));
        Role userRole = roleRepository.findByName("USER").orElseThrow(
                ()-> new RuntimeException("Default role not found"));
        newUser.setRoles(Set.of(userRole));
        userRepository.save(newUser);
        return new UserRequest(newUser);

    }

    @Override
    public List<UserRequest> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(UserRequest::new).toList();
    }

    @Override
    @Transactional
    public void deleteUser(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(
                ()-> new UsernameNotFoundException("User with email : "+ email +" doesn't exists"));
       userRepository.delete(user);
    }

    @Override
    public UserRequest getUser(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(
                ()-> new ResourceNotFoundException("User with email : "+ email+" doesn't exist"));
        return new UserRequest(user);
    }

    @Override
    @Transactional
    public void deleteUserById(Long id){
        User user = userRepository.findById(id).orElseThrow(
                ()->new ResourceNotFoundException("User with id : "+ id+" doesn't exists"));
        userRepository.delete(user);
    }
}
