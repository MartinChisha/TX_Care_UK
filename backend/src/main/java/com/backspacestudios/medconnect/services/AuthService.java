package com.backspacestudios.medconnect.services;

import com.backspacestudios.medconnect.config.JwtUtil;
import com.backspacestudios.medconnect.dto.JwtResponse;
import com.backspacestudios.medconnect.dto.LoginRequest;
import com.backspacestudios.medconnect.dto.SignupRequest;
import com.backspacestudios.medconnect.entity.User;
import com.backspacestudios.medconnect.entity.UserRole;
import com.backspacestudios.medconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Transactional
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtil.generateJwtToken(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new JwtResponse(jwt, user.getUserId(), user.getEmail(), user.getRole().name());
    }

    @Transactional
    public void registerUser(SignupRequest signupRequest) {
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            throw new RuntimeException("Email already in use");
        }

        // Determine requested role
        UserRole requestedRole = UserRole.CLIENT;
        if (signupRequest.getRole() != null && !signupRequest.getRole().isBlank()) {
            try {
                requestedRole = UserRole.valueOf(signupRequest.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid role: " + signupRequest.getRole() + 
                        ". Allowed: CLIENT, PROFESSIONAL, ADMIN, SYSTEM_ADMIN");
            }
        }

        // Check permissions based on authentication status
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAuthenticated = auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);

        if (!isAuthenticated && requestedRole != UserRole.CLIENT) {
            throw new RuntimeException("Public signup only allowed for CLIENT role.");
        }

        if (isAuthenticated) {
            User currentUser = userRepository.findByEmail(auth.getName())
                    .orElseThrow(() -> new RuntimeException("Current user not found"));
            UserRole currentRole = currentUser.getRole();

            // Permission rules:
            // - SYSTEM_ADMIN can create any role
            // - ADMIN can create CLIENT and PROFESSIONAL
            // - Others can only create CLIENT (already covered by public rule)
            if (requestedRole == UserRole.SYSTEM_ADMIN && currentRole != UserRole.SYSTEM_ADMIN) {
                throw new RuntimeException("Only SYSTEM_ADMIN can create another SYSTEM_ADMIN.");
            }
            if (requestedRole == UserRole.ADMIN && currentRole != UserRole.SYSTEM_ADMIN) {
                throw new RuntimeException("Only SYSTEM_ADMIN can create ADMIN.");
            }
            if (requestedRole == UserRole.PROFESSIONAL && currentRole != UserRole.SYSTEM_ADMIN && currentRole != UserRole.ADMIN) {
                throw new RuntimeException("Only SYSTEM_ADMIN or ADMIN can create PROFESSIONAL.");
            }
        }

        // Create user
        User user = new User();
        user.setEmail(signupRequest.getEmail());
        user.setPasswordHash(passwordEncoder.encode(signupRequest.getPassword()));
        user.setFirstName(signupRequest.getFirstName());
        user.setLastName(signupRequest.getLastName());
        user.setPhone(signupRequest.getPhone());
        user.setDateOfBirth(signupRequest.getDateOfBirth());
        user.setIsActive(true);
        user.setRole(requestedRole);

        OffsetDateTime now = OffsetDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        userRepository.save(user);
    }
}