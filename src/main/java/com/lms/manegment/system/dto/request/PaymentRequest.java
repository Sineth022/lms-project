package com.lms.manegment.system.dto.request;

import com.lms.manegment.system.entity.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {
    @NotNull
    private Long courseId;
    private Long studentId; // for admin use
    @NotNull
    private PaymentMethod paymentMethod;
    private String notes;
}
