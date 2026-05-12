package com.dolphin.platform.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dolphin.platform.config.JWTService;
import com.dolphin.platform.dto.LoginResponse;
import com.dolphin.platform.dto.LoginUserDto;
import com.dolphin.platform.dto.UserRequestDto;
import com.dolphin.platform.model.User;
import com.dolphin.platform.request.UpdateProfileRequest;
import com.dolphin.platform.service.AuthenticationService;

import lombok.extern.slf4j.Slf4j;

@RequestMapping("/auth")
@RestController
@Slf4j
@CrossOrigin(origins = {"http://localhost", "http://localhost:3001", "http://bhagifoods.com", "https://theseafoodmart.com", "http://49.207.5.51", "https://bhagifoods.com"})
public class AuthenticationController {
	private final JWTService jwtService;
    
    private final AuthenticationService authenticationService;

    public AuthenticationController(JWTService jwtService, AuthenticationService authenticationService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
    }

    @PostMapping("/signup")
    public ResponseEntity<User> register(@RequestBody UserRequestDto registerUserDto) {
    	log.info("signup...");
        User registeredUser = authenticationService.signup(registerUserDto);
        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody LoginUserDto loginUserDto) {
        User authenticatedUser = authenticationService.authenticate(loginUserDto);
        String jwtToken = jwtService.generateToken(authenticatedUser);
        LoginResponse loginResponse = LoginResponse.builder().token(jwtToken).expiresIn(jwtService.getExpirationTime()).user(authenticatedUser).build();
        return ResponseEntity.ok(loginResponse);
    }
    
    @PostMapping("/otpLogin")
    public ResponseEntity<?> otpLogin(@RequestBody LoginUserDto loginUserDto) {
        //User authenticatedUser = authenticationService.authenticate(loginUserDto);
    	try {
            log.info("Attempting OTP login for mobile: {}", loginUserDto.getMobile());

            User authenticatedUser = authenticationService.findByMobile(loginUserDto);
            log.info("Found user: {}", authenticatedUser);

            if (authenticatedUser != null && loginUserDto.getOtp().equalsIgnoreCase(authenticatedUser.getOtp())) {
                String jwtToken = jwtService.generateToken(authenticatedUser);
                LoginResponse loginResponse = LoginResponse.builder()
                        .token(jwtToken)
                        .expiresIn(jwtService.getExpirationTime())
                        .user(authenticatedUser)
                        .build();

                log.info("Login successful. Response: {}", loginResponse);
                return ResponseEntity.ok(loginResponse);
            } else {
                log.warn("OTP verification failed for user: {}", loginUserDto.getMobile());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid OTP or user not found.");
            }

        } catch (Exception e) {
            log.error("Error during OTP login", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred during OTP login. Please try again later.");
        }
    	
    }
    @GetMapping("/get-all-users")
    public ResponseEntity<List<User>> getAllUsers(){
    	List<User> users = authenticationService.getAllUsers();
    	return ResponseEntity.ok(users);
    }
    
    @PostMapping("/msg91OTPLogin")
    public ResponseEntity<User> msg91OTPLogin(@RequestBody LoginUserDto loginUserDto){
    	User res = authenticationService.msg91OTPLogin(loginUserDto);
    	log.info("User...{}", res);
    	return ResponseEntity.ok(res);
    }
    
    @PutMapping("/updateProfile")
    public ResponseEntity<?> updateProfile(@RequestBody UpdateProfileRequest request) {
        try {
            User updatedUser = authenticationService.updateProfile(request);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error updating profile: " + e.getMessage());
        }
    }
    
    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUserById(@PathVariable String id) {
        try {
            User user = authenticationService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }
    
    
}
