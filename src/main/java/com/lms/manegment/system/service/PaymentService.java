package com.lms.manegment.system.service;

import com.lms.manegment.system.dto.request.PaymentRequest;
import com.lms.manegment.system.dto.response.PaymentResponse;
import com.lms.manegment.system.entity.enums.PaymentStatus;
import java.util.List;

public interface PaymentService {
    PaymentResponse createPayment(String studentEmail, PaymentRequest request);
    PaymentResponse getPaymentById(Long id);
    List<PaymentResponse> getStudentPayments(Long studentId);
    List<PaymentResponse> getCoursePayments(Long courseId);
    List<PaymentResponse> getAllPayments();
    PaymentResponse updatePaymentStatus(Long paymentId, PaymentStatus status);
}
