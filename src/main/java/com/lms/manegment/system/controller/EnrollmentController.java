package com.lms.manegment.system.controller;

import com.lms.manegment.system.dto.request.EnrollmentRequest;
import com.lms.manegment.system.dto.response.ApiResponse;
import com.lms.manegment.system.dto.response.EnrollmentResponse;
import com.lms.manegment.system.entity.enums.EnrollmentStatus;
import com.lms.manegment.system.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody EnrollmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Enrolled successfully",
                        enrollmentService.enroll(userDetails.getUsername(), request)));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getStudentEnrollments(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.success("Enrollments retrieved",
                enrollmentService.getStudentEnrollments(studentId)));
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getCourseEnrollments(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Course enrollments retrieved",
                enrollmentService.getCourseEnrollments(courseId)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> updateStatus(
            @PathVariable Long id, @RequestParam EnrollmentStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated",
                enrollmentService.updateStatus(id, status)));
    }

    @PutMapping("/{id}/progress")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> updateProgress(
            @PathVariable Long id, @RequestParam Double progress) {
        return ResponseEntity.ok(ApiResponse.success("Progress updated",
                enrollmentService.updateProgress(id, progress)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelEnrollment(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        enrollmentService.cancelEnrollment(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Enrollment cancelled"));
    }
}
