package com.lms.manegment.system.service;

import com.lms.manegment.system.dto.response.StudentResponse;
import java.util.List;

public interface StudentService {
    StudentResponse getStudentById(Long id);
    StudentResponse getStudentByUserId(Long userId);
    List<StudentResponse> getAllStudents();
    List<StudentResponse> searchStudents(String name);
    void deleteStudent(Long id);
}
