package com.lms.manegment.system.service.impl;

import com.lms.manegment.system.dto.request.EnrollmentRequest;
import com.lms.manegment.system.dto.response.EnrollmentResponse;
import com.lms.manegment.system.entity.*;
import com.lms.manegment.system.entity.enums.EnrollmentStatus;
import com.lms.manegment.system.entity.enums.PaymentStatus;
import com.lms.manegment.system.entity.enums.Role;
import com.lms.manegment.system.exception.BadRequestException;
import com.lms.manegment.system.exception.ResourceNotFoundException;
import com.lms.manegment.system.exception.UnauthorizedException;
import com.lms.manegment.system.repository.*;
import com.lms.manegment.system.service.EmailService;
import com.lms.manegment.system.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final EmailService emailService;
    private final ModelMapper modelMapper;

    @Override
    public EnrollmentResponse enroll(String studentEmail, EnrollmentRequest request) {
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

        if (!course.isActive()) throw new BadRequestException("Course is not active");

        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, request.getCourseId())) {
            throw new BadRequestException("Student is already enrolled in this course");
        }

        // Check max students
        if (course.getMaxStudents() != null) {
            long count = enrollmentRepository.findByCourseId(course.getId()).stream()
                    .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE).count();
            if (count >= course.getMaxStudents()) {
                throw new BadRequestException("Course is full");
            }
        }

        // Check if payment is required and completed
        if (course.getPrice().compareTo(java.math.BigDecimal.ZERO) > 0) {
            boolean paid = paymentRepository.existsByStudentIdAndCourseIdAndStatus(
                    studentId, course.getId(), PaymentStatus.COMPLETED);
            if (!paid) throw new BadRequestException("Payment required to enroll in this course");
        }

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .status(EnrollmentStatus.ACTIVE)
                .progress(0.0)
                .build();

        enrollment = enrollmentRepository.save(enrollment);
        emailService.sendEnrollmentConfirmation(
                student.getUser().getEmail(),
                student.getUser().getFirstName(),
                course.getTitle()
        );

        return mapToResponse(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getCourseEnrollments(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public EnrollmentResponse updateStatus(Long enrollmentId, EnrollmentStatus status) {
        Enrollment enrollment = findById(enrollmentId);
        enrollment.setStatus(status);
        if (status == EnrollmentStatus.COMPLETED) {
            enrollment.setProgress(100.0);
            enrollment.setCompletedAt(LocalDateTime.now());
        }
        return mapToResponse(enrollmentRepository.save(enrollment));
    }

    @Override
    public EnrollmentResponse updateProgress(Long enrollmentId, Double progress) {
        if (progress < 0 || progress > 100) throw new BadRequestException("Progress must be between 0 and 100");
        Enrollment enrollment = findById(enrollmentId);
        enrollment.setProgress(progress);
        if (progress == 100.0) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());
        }
        return mapToResponse(enrollmentRepository.save(enrollment));
    }

    @Override
    public void cancelEnrollment(Long enrollmentId, String email) {
        Enrollment enrollment = findById(enrollmentId);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != Role.ADMIN &&
                !enrollment.getStudent().getUser().getEmail().equals(email)) {
            throw new UnauthorizedException("Not authorized to cancel this enrollment");
        }
        enrollment.setStatus(EnrollmentStatus.DROPPED);
        enrollmentRepository.save(enrollment);
    }

    private Enrollment findById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
    }

    private EnrollmentResponse mapToResponse(Enrollment e) {
        return modelMapper.map(e, EnrollmentResponse.class);
    }
}
