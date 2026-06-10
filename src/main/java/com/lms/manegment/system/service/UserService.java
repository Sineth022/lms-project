package com.lms.manegment.system.service;

import com.lms.manegment.system.dto.request.ChangeEmailRequest;
import com.lms.manegment.system.dto.request.ChangePasswordRequest;
import com.lms.manegment.system.dto.request.UpdateProfileRequest;
import com.lms.manegment.system.dto.response.UserResponse;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    UserResponse getCurrentUser(String email);
    UserResponse updateProfile(String email, UpdateProfileRequest request);
    void changePassword(String email, ChangePasswordRequest request);
    void initiateEmailChange(String email, ChangeEmailRequest request);
    void confirmEmailChange(String token);
    String uploadProfilePicture(String email, MultipartFile file);
}
