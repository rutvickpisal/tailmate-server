package com.pcodes.tailmate.user;

import com.pcodes.tailmate.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserRepository userRepo;

    @GetMapping("/getUser")
    public UserDetailsResponseDTO validateAndGetUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        String fullName = user.getFirstName() + " " + user.getLastName();
        return new UserDetailsResponseDTO(fullName, user.getPhoneNumber());
    }
}
