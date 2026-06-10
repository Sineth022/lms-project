package com.lms.manegment.system.service;

import com.lms.manegment.system.dto.request.EnrollmentRequest;
import com.lms.manegment.system.dto.response.EnrollmentResponse;
import com.lms.manegment.system.entity.enums.EnrollmentStatus;
import java.util.List;

public interface EnrollmentService {
    EnrollmentResponse enroll(String studentEmail, EnrollmentRequest request);
    List<EnrollmentResponse> getStudentEnrollments(Long studentId);
    List<EnrollmentResponse> getCourseEnrollments(Long courseId);
    EnrollmentResponse updateStatus(Long enrollmentId, EnrollmentStatus status);
    EnrollmentResponse updateProgress(Long enrollmentId, Double progress);
    void cancelEnrollment(Long enrollmentId, String email);
}
