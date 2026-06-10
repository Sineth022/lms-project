package com.lms.manegment.system.service.impl;

import com.lms.manegment.system.dto.request.CourseRequest;
import com.lms.manegment.system.dto.response.CourseResponse;
import com.lms.manegment.system.dto.response.TeacherResponse;
import com.lms.manegment.system.entity.Course;
import com.lms.manegment.system.entity.Teacher;
import com.lms.manegment.system.exception.BadRequestException;
import com.lms.manegment.system.exception.ResourceNotFoundException;
import com.lms.manegment.system.repository.CourseRepository;
import com.lms.manegment.system.repository.TeacherRepository;
import com.lms.manegment.system.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final ModelMapper modelMapper;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public CourseResponse createCourse(CourseRequest request) {
        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .level(request.getLevel())
                .maxStudents(request.getMaxStudents())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();

        if (request.getTeacherId() != null) {
            Teacher teacher = teacherRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
            course.setTeacher(teacher);
        }

        course = courseRepository.save(course);
        return mapToResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        return mapToResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getActiveCourses() {
        return courseRepository.findByActiveTrue().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getCoursesByTeacher(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = findById(id);
        if (request.getTitle() != null) course.setTitle(request.getTitle());
        if (request.getDescription() != null) course.setDescription(request.getDescription());
        if (request.getPrice() != null) course.setPrice(request.getPrice());
        if (request.getCategory() != null) course.setCategory(request.getCategory());
        if (request.getLevel() != null) course.setLevel(request.getLevel());
        if (request.getMaxStudents() != null) course.setMaxStudents(request.getMaxStudents());
        if (request.getStartDate() != null) course.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) course.setEndDate(request.getEndDate());
        if (request.getTeacherId() != null) {
            Teacher teacher = teacherRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
            course.setTeacher(teacher);
        }
        return mapToResponse(courseRepository.save(course));
    }

    @Override
    public void deleteCourse(Long id) {
        Course course = findById(id);
        course.setActive(false);
        courseRepository.save(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> searchCourses(String keyword) {
        return courseRepository.searchByTitle(keyword).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public String uploadThumbnail(Long courseId, MultipartFile file) {
        Course course = findById(courseId);
        if (file.isEmpty()) throw new BadRequestException("File is empty");
        try {
            Path uploadPath = Paths.get(uploadDir, "thumbnails");
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
            String ext = getExtension(file.getOriginalFilename());
            String filename = "thumb_" + courseId + "_" + UUID.randomUUID() + ext;
            Files.copy(file.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            String path = "/uploads/thumbnails/" + filename;
            course.setThumbnailUrl(path);
            courseRepository.save(course);
            return path;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload thumbnail");
        }
    }

    private Course findById(Long id) {
        return courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }

    private CourseResponse mapToResponse(Course course) {
        CourseResponse response = modelMapper.map(course, CourseResponse.class);
        if (course.getTeacher() != null) {
            TeacherResponse tr = new TeacherResponse();
            tr.setId(course.getTeacher().getId());
            tr.setTeacherId(course.getTeacher().getTeacherId());
            tr.setFirstName(course.getTeacher().getUser().getFirstName());
            tr.setLastName(course.getTeacher().getUser().getLastName());
            tr.setEmail(course.getTeacher().getUser().getEmail());
            tr.setSpecialization(course.getTeacher().getSpecialization());
            response.setTeacher(tr);
        }
        response.setEnrollmentCount(course.getEnrollments() != null ? course.getEnrollments().size() : 0);
        return response;
    }

    private String getExtension(String filename) {
        if (filename == null) return ".jpg";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : ".jpg";
    }
}
