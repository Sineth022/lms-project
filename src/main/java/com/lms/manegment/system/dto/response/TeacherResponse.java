package com.lms.manegment.system.dto.response;

import lombok.Data;

@Data
public class TeacherResponse {
    private Long id;
    private String teacherId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String profilePicture;
    private String qualification;
    private String specialization;
    private String bio;
}
