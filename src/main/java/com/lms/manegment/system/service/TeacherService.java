package com.lms.manegment.system.service;

import com.lms.manegment.system.dto.response.TeacherResponse;
import java.util.List;

public interface TeacherService {
    TeacherResponse getTeacherById(Long id);
    TeacherResponse getTeacherByUserId(Long userId);
    List<TeacherResponse> getAllTeachers();
    void deleteTeacher(Long id);
}
