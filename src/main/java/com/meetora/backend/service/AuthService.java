package com.meetora.backend.service;

import com.meetora.backend.dto.request.LoginRequest;
import com.meetora.backend.dto.request.OtpVerifyRequest;
import com.meetora.backend.dto.request.RegisterRequest;
import com.meetora.backend.dto.response.AuthResponse;
import com.meetora.backend.model.OtpToken;
import com.meetora.backend.model.User;
import com.meetora.backend.repository.OtpRepository;
import com.meetora.backend.repository.UserRepository;
import com.meetora.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    public String register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use");
        }

        if (userRepository.existsByUsername(request.getUsername()))
            throw new RuntimeException("Username already taken");

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .profileImageUrl(request.getProfileImageUrl())
                .birthDay(request.getBirthDay())
                .gender(request.getGender())
                .isVerified(false)
                .role("USER")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        userRepository.save(user);

        // generate and send OTP
        sendOtp(request.getEmail());

        return "Registration successful. Check your email for OTP.";
    }

    public void sendOtp(String email) {
        // delete any old OTPs for this email
        otpRepository.deleteAllByEmail(email);

        String code = String.format("%06d", new Random().nextInt(999999));

        OtpToken otp = OtpToken.builder()
                .email(email)
                .otpCode(code)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .used(false)
                .build();

        otpRepository.save(otp);
        emailService.sendOtpEmail(email, code);
    }

    public AuthResponse verifyOtp(OtpVerifyRequest request) {

        OtpToken otp = otpRepository
                .findTopByEmailOrderByExpiresAtDesc(request.getEmail())
                .orElseThrow(() -> new RuntimeException("OTP not found"));

        if (otp.isUsed())
            throw new RuntimeException("OTP already used");

        if (otp.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("OTP has expired");

        if (!otp.getOtpCode().equals(request.getOtpCode()))
            throw new RuntimeException("Invalid OTP code");

        otp.setUsed(true);
        otpRepository.save(otp);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setVerified(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        return AuthResponse.builder()
                .accessToken(jwtUtil.generateAccessToken(user.getEmail()))
                .refreshToken(jwtUtil.generateRefreshToken(user.getEmail()))
                .message("Account verified successfully!")
                .verified(true)
                .build();
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isVerified())
            throw new RuntimeException("Account not verified. Check your email.");

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid password");

        return AuthResponse.builder()
                .accessToken(jwtUtil.generateAccessToken(user.getEmail()))
                .refreshToken(jwtUtil.generateRefreshToken(user.getEmail()))
                .message("Login successful")
                .verified(true)
                .build();
    }

    public String resentOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if(user.isVerified()) {
            throw new RuntimeException("Account is already verified");
        }

        sendOtp(email);

        return "New OTP sent to " + email;
    }
}
