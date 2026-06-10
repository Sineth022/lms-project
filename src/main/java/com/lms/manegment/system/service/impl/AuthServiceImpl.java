package com.lms.manegment.system.service.impl;

import com.lms.manegment.system.dto.request.*;
import com.lms.manegment.system.dto.response.AuthResponse;
import com.lms.manegment.system.dto.response.UserResponse;
import com.lms.manegment.system.entity.*;
import com.lms.manegment.system.entity.enums.Role;
import com.lms.manegment.system.exception.BadRequestException;
import com.lms.manegment.system.exception.ResourceNotFoundException;
import com.lms.manegment.system.exception.UnauthorizedException;
import com.lms.manegment.system.repository.*;
import com.lms.manegment.system.security.CustomUserDetailsService;
import com.lms.manegment.system.security.jwt.JwtUtil;
import com.lms.manegment.system.service.AuthService;
import com.lms.manegment.system.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService userDetailsService;
    private final EmailService emailService;
    private final ModelMapper modelMapper;

    private static final AtomicLong studentCounter = new AtomicLong(1000);
    private static final AtomicLong teacherCounter = new AtomicLong(100);

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(request.getRole())
                .build();

        user = userRepository.save(user);

        // Create role-specific profile
        if (request.getRole() == Role.STUDENT) {
            Student student = Student.builder()
                    .user(user)
                    .studentId("STU" + studentCounter.incrementAndGet())
                    .build();
            student.setId(user.getId());
            studentRepository.save(student);
        } else if (request.getRole() == Role.TEACHER) {
            Teacher teacher = Teacher.builder()
                    .user(user)
                    .teacherId("TCH" + teacherCounter.incrementAndGet())
                    .build();
            teacher.setId(user.getId());
            teacherRepository.save(teacher);
        }

        emailService.sendWelcomeEmail(user.getEmail(), user.getFirstName());

        return generateAuthResponse(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return generateAuthResponse(user);
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (token.isRevoked()) {
            throw new UnauthorizedException("Refresh token has been revoked");
        }

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Refresh token has expired");
        }

        User user = token.getUser();
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());

        String newAccessToken = jwtUtil.generateAccessToken(userDetails);
        String newRefreshToken = jwtUtil.generateRefreshToken(userDetails);

        // Revoke old, create new refresh token
        token.setRevoked(true);
        refreshTokenRepository.save(token);

        saveRefreshToken(user, newRefreshToken);

        UserResponse userResponse = modelMapper.map(user, UserResponse.class);
        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtUtil.getAccessTokenExpiration() / 1000)
                .user(userResponse)
                .build();
    }

    @Override
    public void logout(String accessToken, String refreshToken) {
        // Blacklist the access token
        if (accessToken != null && !accessToken.isEmpty()) {
            try {
                java.util.Date expiry = jwtUtil.extractExpiration(accessToken);
                BlacklistedToken blacklisted = BlacklistedToken.builder()
                        .token(accessToken)
                        .expiresAt(expiry.toInstant()
                                .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime())
                        .build();
                blacklistedTokenRepository.save(blacklisted);
            } catch (Exception e) {
                log.warn("Could not blacklist access token: {}", e.getMessage());
            }
        }

        // Revoke refresh token
        if (refreshToken != null && !refreshToken.isEmpty()) {
            refreshTokenRepository.findByToken(refreshToken)
                    .ifPresent(rt -> {
                        rt.setRevoked(true);
                        refreshTokenRepository.save(rt);
                    });
        }
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setPasswordResetToken(token);
            user.setPasswordResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
            userRepository.save(user);
            emailService.sendPasswordResetEmail(user.getEmail(), token);
        });
        // Don't reveal if email exists or not
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByPasswordResetToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset token"));

        if (user.getPasswordResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);

        // Revoke all refresh tokens for security
        refreshTokenRepository.revokeAllByUserId(user.getId());

        userRepository.save(user);
    }

    private AuthResponse generateAuthResponse(User user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String accessToken = jwtUtil.generateAccessToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        saveRefreshToken(user, refreshToken);

        UserResponse userResponse = modelMapper.map(user, UserResponse.class);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtUtil.getAccessTokenExpiration() / 1000)
                .user(userResponse)
                .build();
    }

    private void saveRefreshToken(User user, String token) {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(
                        jwtUtil.getRefreshTokenExpiration() / 1000))
                .build();
        refreshTokenRepository.save(refreshToken);
    }
}
