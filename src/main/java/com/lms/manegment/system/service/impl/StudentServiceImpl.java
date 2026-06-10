package com.lms.manegment.system.service.impl;

import com.lms.manegment.system.dto.response.StudentResponse;
import com.lms.manegment.system.entity.Student;
import com.lms.manegment.system.exception.ResourceNotFoundException;
import com.lms.manegment.system.repository.StudentRepository;
import com.lms.manegment.system.repository.UserRepository;
import com.lms.manegment.system.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return mapToResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentByUserId(Long userId) {
        return mapToResponse(studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found for user: " + userId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> searchStudents(String name) {
        return studentRepository.searchByName(name).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public void deleteStudent(Long id) {
        Student student = findById(id);
        student.getUser().setEnabled(false);
        userRepository.save(student.getUser());
    }

    private Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }

    private StudentResponse mapToResponse(Student s) {
        StudentResponse r = new StudentResponse();
        r.setId(s.getId());
        r.setStudentId(s.getStudentId());
        r.setFirstName(s.getUser().getFirstName());
        r.setLastName(s.getUser().getLastName());
        r.setEmail(s.getUser().getEmail());
        r.setPhone(s.getUser().getPhone());
        r.setProfilePicture(s.getUser().getProfilePicture());
        r.setDateOfBirth(s.getDateOfBirth());
        r.setAddress(s.getAddress());
        r.setGuardianName(s.getGuardianName());
        r.setGuardianPhone(s.getGuardianPhone());
        r.setGrade(s.getGrade());
        return r;
    }
}
