package com.hotelbooking.system.Controller;

import com.hotelbooking.system.Request.LoginRequest;
import com.hotelbooking.system.Request.SignUpRequest;
import com.hotelbooking.system.Response.JwtResponse;
import com.hotelbooking.system.Security.Jwt.JwtUtils;
import com.hotelbooking.system.Security.user.HotelUserDetails;
import com.hotelbooking.system.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest request){
        try {
            userService.registerUser(request);
            return ResponseEntity.ok("Registered");
        }
        catch (Exception e){
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest request){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(),request.password()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.getJwtTokenForUser(authentication);
        HotelUserDetails hotelUserDetails = (HotelUserDetails) authentication.getPrincipal();
        List<String> roles = hotelUserDetails.getAuthorities()
                .stream().map(GrantedAuthority::getAuthority).toList();
        return ResponseEntity.ok(new JwtResponse(
                hotelUserDetails.getId(),
                hotelUserDetails.getEmail(),
                jwt,
                roles));
    }
}
