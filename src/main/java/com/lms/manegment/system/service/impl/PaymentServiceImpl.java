package com.lms.manegment.system.service.impl;

import com.lms.manegment.system.dto.request.PaymentRequest;
import com.lms.manegment.system.dto.response.PaymentResponse;
import com.lms.manegment.system.entity.*;
import com.lms.manegment.system.entity.enums.PaymentStatus;
import com.lms.manegment.system.entity.enums.Role;
import com.lms.manegment.system.exception.BadRequestException;
import com.lms.manegment.system.exception.ResourceNotFoundException;
import com.lms.manegment.system.repository.*;
import com.lms.manegment.system.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    public PaymentResponse createPayment(String studentEmail, PaymentRequest request) {
        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Long studentId;
        if (request.getStudentId() != null && user.getRole() == Role.ADMIN) {
            studentId = request.getStudentId();
        } else {
            Student s = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new BadRequestException("Student profile not found"));
            studentId = s.getId();
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        // Check if already paid
        if (paymentRepository.existsByStudentIdAndCourseIdAndStatus(
                studentId, course.getId(), PaymentStatus.COMPLETED)) {
            throw new BadRequestException("Payment already completed for this course");
        }

        Payment payment = Payment.builder()
                .student(student)
                .course(course)
                .amount(course.getPrice())
                .paymentMethod(request.getPaymentMethod())
                .notes(request.getNotes())
                .transactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .status(PaymentStatus.COMPLETED) // Simplified - in production, integrate payment gateway
                .paidAt(LocalDateTime.now())
                .build();

        payment = paymentRepository.save(payment);
        return mapToResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        return mapToResponse(paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getStudentPayments(Long studentId) {
        return paymentRepository.findByStudentId(studentId).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getCoursePayments(Long courseId) {
        return paymentRepository.findByCourseId(courseId).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public PaymentResponse updatePaymentStatus(Long paymentId, PaymentStatus status) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        payment.setStatus(status);
        if (status == PaymentStatus.COMPLETED) payment.setPaidAt(LocalDateTime.now());
        return mapToResponse(paymentRepository.save(payment));
    }

    private PaymentResponse mapToResponse(Payment p) {
        return modelMapper.map(p, PaymentResponse.class);
    }
}
