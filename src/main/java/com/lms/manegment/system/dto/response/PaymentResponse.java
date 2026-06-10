package com.lms.manegment.system.dto.response;

import com.lms.manegment.system.entity.enums.PaymentMethod;
import com.lms.manegment.system.entity.enums.PaymentStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentResponse {
    private Long id;
    private StudentResponse student;
    private CourseResponse course;
    private BigDecimal amount;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private String transactionId;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
