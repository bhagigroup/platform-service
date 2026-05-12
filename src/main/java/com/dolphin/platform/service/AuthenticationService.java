package com.dolphin.platform.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.dolphin.platform.dto.LoginUserDto;
import com.dolphin.platform.dto.UserRequestDto;
import com.dolphin.platform.model.User;
import com.dolphin.platform.repository.UserRepo;
import com.dolphin.platform.request.Msg91VerifyRequest;
import com.dolphin.platform.request.UpdateProfileRequest;
import com.dolphin.platform.request.UpdateProfileRequest;
import com.dolphin.platform.utility.SMSUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthenticationService {
	private final UserRepo userRepository;
    
    private final PasswordEncoder passwordEncoder;
    private final SMSUtil smsUtil;
    
    private final AuthenticationManager authenticationManager;
    private static final SecureRandom random = new SecureRandom();
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final String MSG91_URL = "https://control.msg91.com/api/v5/widget/verifyAccessToken";
    private final String AUTH_KEY = "443560AVdE5wsg7mb684ad6b6P1";

    public User signup(UserRequestDto input) {
        try {
            log.info("Received signup request: {}", input);

            // Set default password and OTP
            String defaultPassword = "123456";
            int otp = 100000 + random.nextInt(900000);
            String body = String.valueOf(otp)+ " is your otp for login at Bhagi foods.";
            smsUtil.sendSms("+91"+input.getMobile(), body);
            //sendGridUtil.sendMail();
            input.setPassword(defaultPassword);
            input.setOtp(String.valueOf(defaultPassword));

            Optional<User> optionalUser = userRepository.findByMobile(input.getMobile());

            if (optionalUser.isPresent()) {
                // If user already exists, update OTP and return
                User existingUser = optionalUser.get();
                existingUser.setOtp(String.valueOf(otp));
                User updatedUser = userRepository.save(existingUser);
                log.info("Existing user found. OTP updated: {}", updatedUser);
                return updatedUser;
            } else {
                // If user does not exist, create new one
                User newUser = User.builder()
                    .username(input.getMobile())
                    .password(passwordEncoder.encode(defaultPassword))
                    .fullname(input.getFullname())
                    .mobile(input.getMobile())
                    .otp(String.valueOf(otp))
                    .build();

                User savedUser = userRepository.save(newUser);
                log.info("New user created: {}", savedUser);
                return savedUser;
            }

        } catch (Exception e) {
            log.error("Error during signup: ", e);
            return null;
        }
    }

    public User authenticate(LoginUserDto input) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getUsername(),
                        input.getPassword()
                )
        );
        return userRepository.findByUsername(input.getUsername())
                .orElseThrow();
    }
    
    public User findByMobile(LoginUserDto input) {
    	log.info("aksdfj..{}", input);
    	User user = userRepository.findByMobile(input.getMobile())
                .orElseThrow();
    	log.info("db user...{}", user);
    	return user;
    }
    
    public List<User> getAllUsers(){
    	List<User> users = userRepository.findAll();
    	return users;
    }
    
    public User msg91OTPLogin(LoginUserDto loginUserDto){
    	log.info("Attempting OTP login for mobile: {}", loginUserDto);

    	Optional<User> optionalUser = userRepository.findByMobile(loginUserDto.getMobile());

        if (optionalUser.isPresent()) {
            // If user already exists, update OTP and return
            User existingUser = optionalUser.get();
            User updatedUser = userRepository.save(existingUser);
            log.info("Existing user found. OTP updated: {}", updatedUser);
            if(msg91TokenVerification(loginUserDto.getToken())) {
            	log.info("Verified....{}", updatedUser);
            	updatedUser.setExistingUser(true);
            	return updatedUser;
            } else {
            	return null;
            }
        } else {
            // If user does not exist, create new one
            User newUser = User.builder()
                .username(loginUserDto.getMobile())
                .mobile(loginUserDto.getMobile())
                .build();

            User savedUser = userRepository.save(newUser);
            log.info("New user created: {}", savedUser);
            if(msg91TokenVerification(loginUserDto.getToken())) {
            	savedUser.setExistingUser(false);
            	return savedUser;
            } else {
            	return null;
            }
        }
    }
    
    public Boolean msg91TokenVerification(String accessToken) {
    	try {
            // Prepare Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Prepare Body
            Msg91VerifyRequest body = new Msg91VerifyRequest(AUTH_KEY, accessToken);
            HttpEntity<Msg91VerifyRequest> request = new HttpEntity<>(body, headers);

            // Execute POST
            ResponseEntity<Map> response = restTemplate.postForEntity(MSG91_URL, request, Map.class);

            log.info(""+response);
            // MSG91 returns "type": "success" if valid
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            	log.info("successfully verified");
                return "success".equals(response.getBody().get("type"));
            }
        } catch (Exception e) {
            System.err.println("Error verifying with MSG91: " + e.getMessage());
        }
        return false;
    }
    
    public User updateProfile(UpdateProfileRequest request) {
        User user = userRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getId()));

        user.setFullname(request.getFullname());
        user.setEmail(request.getEmail());
        user.setExistingUser(true);

        // Save and return the updated document
        return userRepository.save(user);
    }
    
    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }
}
