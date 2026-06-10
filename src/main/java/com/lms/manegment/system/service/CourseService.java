package com.lms.manegment.system.service;

import com.lms.manegment.system.dto.request.CourseRequest;
import com.lms.manegment.system.dto.response.CourseResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface CourseService {
    CourseResponse createCourse(CourseRequest request);
    CourseResponse getCourseById(Long id);
    List<CourseResponse> getAllCourses();
    List<CourseResponse> getActiveCourses();
    List<CourseResponse> getCoursesByTeacher(Long teacherId);
    CourseResponse updateCourse(Long id, CourseRequest request);
    void deleteCourse(Long id);
    List<CourseResponse> searchCourses(String keyword);
    String uploadThumbnail(Long courseId, MultipartFile file);
}
