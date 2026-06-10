package com.lms.manegment.system.service.impl;

import com.lms.manegment.system.dto.request.ChangeEmailRequest;
import com.lms.manegment.system.dto.request.ChangePasswordRequest;
import com.lms.manegment.system.dto.request.UpdateProfileRequest;
import com.lms.manegment.system.dto.response.UserResponse;
import com.lms.manegment.system.entity.Student;
import com.lms.manegment.system.entity.Teacher;
import com.lms.manegment.system.entity.User;
import com.lms.manegment.system.entity.enums.Role;
import com.lms.manegment.system.exception.BadRequestException;
import com.lms.manegment.system.exception.ResourceNotFoundException;
import com.lms.manegment.system.repository.StudentRepository;
import com.lms.manegment.system.repository.TeacherRepository;
import com.lms.manegment.system.repository.UserRepository;
import com.lms.manegment.system.service.EmailService;
import com.lms.manegment.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final ModelMapper modelMapper;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        User user = findByEmail(email);
        return modelMapper.map(user, UserResponse.class);
    }

    @Override
    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = findByEmail(email);

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhone() != null) {
            if (userRepository.existsByPhone(request.getPhone()) &&
                    !request.getPhone().equals(user.getPhone())) {
                throw new BadRequestException("Phone number already in use");
            }
            user.setPhone(request.getPhone());
        }

        // Update role-specific fields
        if (user.getRole() == Role.STUDENT) {
            studentRepository.findByUserId(user.getId()).ifPresent(student -> {
                if (request.getAddress() != null) student.setAddress(request.getAddress());
                if (request.getGuardianName() != null) student.setGuardianName(request.getGuardianName());
                if (request.getGuardianPhone() != null) student.setGuardianPhone(request.getGuardianPhone());
                if (request.getGrade() != null) student.setGrade(request.getGrade());
                studentRepository.save(student);
            });
        } else if (user.getRole() == Role.TEACHER) {
            teacherRepository.findByUserId(user.getId()).ifPresent(teacher -> {
                if (request.getQualification() != null) teacher.setQualification(request.getQualification());
                if (request.getSpecialization() != null) teacher.setSpecialization(request.getSpecialization());
                if (request.getBio() != null) teacher.setBio(request.getBio());
                teacherRepository.save(teacher);
            });
        }

        user = userRepository.save(user);
        return modelMapper.map(user, UserResponse.class);
    }

    @Override
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = findByEmail(email);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BadRequestException("New password must be different from current password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public void initiateEmailChange(String email, ChangeEmailRequest request) {
        User user = findByEmail(email);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Password is incorrect");
        }

        if (userRepository.existsByEmail(request.getNewEmail())) {
            throw new BadRequestException("Email already in use");
        }

        String token = UUID.randomUUID().toString();
        user.setPendingEmail(request.getNewEmail());
        user.setEmailChangeToken(token);
        user.setEmailChangeTokenExpiry(LocalDateTime.now().plusHours(24));
        userRepository.save(user);

        emailService.sendEmailChangeConfirmation(email, request.getNewEmail(), token);
    }

    @Override
    public void confirmEmailChange(String token) {
        User user = userRepository.findByEmailChangeToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid or expired email change token"));

        if (user.getEmailChangeTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Email change token has expired");
        }

        user.setEmail(user.getPendingEmail());
        user.setPendingEmail(null);
        user.setEmailChangeToken(null);
        user.setEmailChangeTokenExpiry(null);
        userRepository.save(user);
    }

    @Override
    public String uploadProfilePicture(String email, MultipartFile file) {
        if (file.isEmpty()) throw new BadRequestException("File is empty");

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("Only image files are allowed");
        }

        User user = findByEmail(email);

        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

            // Delete old profile picture
            if (user.getProfilePicture() != null) {
                Path oldFile = uploadPath.resolve(Paths.get(user.getProfilePicture()).getFileName());
                Files.deleteIfExists(oldFile);
            }

            String extension = getExtension(file.getOriginalFilename());
            String filename = "profile_" + user.getId() + "_" + UUID.randomUUID() + extension;
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String picturePath = "/uploads/profile-pics/" + filename;
            user.setProfilePicture(picturePath);
            userRepository.save(user);

            return picturePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload profile picture: " + e.getMessage());
        }
    }

    private User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private String getExtension(String filename) {
        if (filename == null) return ".jpg";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : ".jpg";
    }
}
