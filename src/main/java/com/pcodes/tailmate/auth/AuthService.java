package com.pcodes.tailmate.auth;

import com.pcodes.tailmate.auth.dto.ApiResponse;
import com.pcodes.tailmate.auth.dto.LoginRequest;
import com.pcodes.tailmate.auth.dto.RegisterRequest;
import com.pcodes.tailmate.security.JwtUtil;
import com.pcodes.tailmate.user.User;
import com.pcodes.tailmate.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;


    public void registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }


        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(hashedPassword);

        userRepository.save(user);
    }

    public ResponseEntity<?> loginUser(LoginRequest request) {
//        User user = userRepository.findByEmail(request.getEmail());
//
//        if (user == null) {
//            return ResponseEntity
//                    .status(HttpStatus.UNAUTHORIZED)
//                    .body(new ApiResponse("Invalid email or password", false));
//        }
//
//        if (!encoder.matches(request.getPassword(), user.getPassword())) {
//            return ResponseEntity
//                    .status(HttpStatus.UNAUTHORIZED)
//                    .body(new ApiResponse("Invalid email or password", false));
//        }
//
//        return ResponseEntity
//                .ok(new ApiResponse("Login successful", true));
        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (Exception e) {
            e.printStackTrace(); // Log the real cause
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("Login failed: " + e.getMessage(), false));
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        final String jwt = jwtUtil.generateToken(userDetails.getUsername());

        return ResponseEntity.ok(new AuthResponse(jwt));
    }
}
