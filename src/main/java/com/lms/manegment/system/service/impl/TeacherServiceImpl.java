package com.lms.manegment.system.service.impl;

import com.lms.manegment.system.dto.response.TeacherResponse;
import com.lms.manegment.system.entity.Teacher;
import com.lms.manegment.system.exception.ResourceNotFoundException;
import com.lms.manegment.system.repository.TeacherRepository;
import com.lms.manegment.system.repository.UserRepository;
import com.lms.manegment.system.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherById(Long id) {
        return mapToResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherByUserId(Long userId) {
        return mapToResponse(teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found for user: " + userId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherResponse> getAllTeachers() {
        return teacherRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public void deleteTeacher(Long id) {
        Teacher teacher = findById(id);
        teacher.getUser().setEnabled(false);
        userRepository.save(teacher.getUser());
    }

    private Teacher findById(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found: " + id));
    }

    private TeacherResponse mapToResponse(Teacher t) {
        TeacherResponse r = new TeacherResponse();
        r.setId(t.getId());
        r.setTeacherId(t.getTeacherId());
        r.setFirstName(t.getUser().getFirstName());
        r.setLastName(t.getUser().getLastName());
        r.setEmail(t.getUser().getEmail());
        r.setPhone(t.getUser().getPhone());
        r.setProfilePicture(t.getUser().getProfilePicture());
        r.setQualification(t.getQualification());
        r.setSpecialization(t.getSpecialization());
        r.setBio(t.getBio());
        return r;
    }
}
