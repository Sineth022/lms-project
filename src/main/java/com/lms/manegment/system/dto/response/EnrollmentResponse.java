package com.lms.manegment.system.dto.response;

import com.lms.manegment.system.entity.enums.EnrollmentStatus;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EnrollmentResponse {
    private Long id;
    private StudentResponse student;
    private CourseResponse course;
    private EnrollmentStatus status;
    private Double progress;
    private LocalDateTime enrolledAt;
    private LocalDateTime completedAt;
}
