package com.lms.manegment.system.dto.response;

import com.lms.manegment.system.entity.enums.Role;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Role role;
    private String profilePicture;
    private boolean enabled;
    private LocalDateTime createdAt;
}
