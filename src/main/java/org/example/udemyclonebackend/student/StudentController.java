package org.example.udemyclonebackend.student;

import lombok.RequiredArgsConstructor;
import org.example.udemyclonebackend.course.dto.CourseInfoDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;
    @PostMapping("/enroll")
    public ResponseEntity<String > enrollCourse(@RequestBody List<String >coursesIds, Principal principal){
        studentService.enrollCourse(coursesIds, principal.getName());
        return ResponseEntity.ok("Course Enrolled Successfully");
    }

    @GetMapping("/enrolled-courses")
    public List<CourseInfoDto> findAllEnrolledCoursesByStudent(Principal principal) {
        return studentService.findAllEnrolledCoursesByStudent(principal.getName());

    }
}
