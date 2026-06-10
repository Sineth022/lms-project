package com.lms.manegment.system.dto.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String firstName;
    private String lastName;
    private String phone;
    // Student specific
    private String address;
    private String guardianName;
    private String guardianPhone;
    private String grade;
    // Teacher specific
    private String qualification;
    private String specialization;
    private String bio;
}
