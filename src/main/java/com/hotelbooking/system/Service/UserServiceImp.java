package com.hotelbooking.system.Service;

import com.hotelbooking.system.Exception.InternalServerException;
import com.hotelbooking.system.Exception.ResourceNotFoundException;
import com.hotelbooking.system.Model.Role;
import com.hotelbooking.system.Model.User;
import com.hotelbooking.system.Repository.RoleRepository;
import com.hotelbooking.system.Repository.UserRepository;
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
    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())){
            throw new IllegalArgumentException("User already Exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRoles()==null || user.getRoles().isEmpty()){
            Role userRole = roleRepository.findByName("USER").orElseThrow(
                    ()-> new RuntimeException("Default role not found"));
            user.setRoles(Set.of(userRole));
        }
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional
    public void deleteUser(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(
                ()-> new UsernameNotFoundException("User with email : \"+ email +\" doesn't exists"));
       userRepository.delete(user);
    }

    @Override
    public User getUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(
                ()-> new ResourceNotFoundException("User with email : "+ email+" doesn't exist"));
    }

    @Override
    @Transactional
    public void deleteUserById(Long id){
        User user = userRepository.findById(id).orElseThrow(
                ()->new ResourceNotFoundException("User with id : "+ id+" doesn't exists"));
        userRepository.delete(user);
    }
}
