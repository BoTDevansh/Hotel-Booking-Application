package com.hotelbooking.system.Security.user;

import com.hotelbooking.system.Model.User;
import com.hotelbooking.system.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HotelUserDetailsService implements UserDetailsService {
    private final UserRepository userRepo;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepo.findByEmailWithRoles(email).orElseThrow(() ->
                new UsernameNotFoundException("User not found with username : "+ email));
        return HotelUserDetails.buildUserDetails(user);
    }
}
