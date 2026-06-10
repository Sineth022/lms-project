package com.lms.manegment.system.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String category;
    private String level;
    private Integer maxStudents;
    private LocalDate startDate;
    private LocalDate endDate;
    private String thumbnailUrl;
    private boolean active;
    private TeacherResponse teacher;
    private int enrollmentCount;
    private LocalDateTime createdAt;
}
