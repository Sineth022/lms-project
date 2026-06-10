package com.lms.manegment.system.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CourseRequest {
    @NotBlank
    private String title;

    private String description;

    @NotNull @DecimalMin("0.0")
    private BigDecimal price;

    private String category;
    private String level;
    private Integer maxStudents;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long teacherId;
}
