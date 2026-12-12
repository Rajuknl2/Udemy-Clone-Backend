package org.example.udemyclonebackend.student;

import lombok.RequiredArgsConstructor;
import org.example.udemyclonebackend.course.dto.CourseInfoDto;
import org.example.udemyclonebackend.dao.*;
import org.example.udemyclonebackend.entity.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentDao studentDao;
    private final EnrollCourseDao enrollCourseDao;
    private final CourseDao courseDao;
    private final TeacherDao teacherDao;
    private final SiteAdminDao siteAdminDao;

    @Transactional(readOnly = true)
    public List<CourseInfoDto> findAllEnrolledCoursesByStudent(String username) {
        return enrollCourseDao.findAllEnrollCoursesByStudent(username);
    }

    @Transactional
    public void enrollCourse(List<String> courseIds, String username) {
        Student student = getStudent(username);

        for (String courseId : courseIds) {
            Course course = getCourse(courseId);

            // Check if already enrolled
            Optional<EnrollCourse> enrollCourseOptional = enrollCourseDao.findByStudentNameAndCourseId(
                    username, UUID.fromString(courseId)
            );

            if (enrollCourseOptional.isPresent()) {
                System.out.println("%s course already enrolled by %s"
                        .formatted(course.getTitle(), student.getUsername()));
                continue;
            }

            course.setStudentCount(course.getStudentCount() + 1 );
            EnrollCourse enrollCourse = new EnrollCourse();
            enrollCourse.setStudent(student);
            enrollCourse.setCourse(course);
            enrollCourse.setCompleted(false);
            enrollCourse.setRating(0);

            enrollCourseDao.save(enrollCourse);

            // Safely calculate fees (defaults to 0 if null)
            BigDecimal fees = course.getFees() != null ? course.getFees() : BigDecimal.ZERO;
            double tenPercentOfFees = fees.doubleValue() * 0.1;
            double ninetyPercentOfFees = fees.doubleValue() * 0.9;

            // Update Teacher Net Worth safely
            if (course.getTeacher() != null) {
                try {
                    Teacher teacher = getTeacher(course.getTeacher().getUsername());
                    BigDecimal currentNetWorth = teacher.getNetWorth() != null ? teacher.getNetWorth() : BigDecimal.ZERO;
                    teacher.setNetWorth(currentNetWorth.add(BigDecimal.valueOf(ninetyPercentOfFees)));
                    teacherDao.save(teacher);
                } catch (Exception e) {
                    System.out.println("Could not update teacher net worth: " + e.getMessage());
                }
            }

            // Update Site Admin Share safely (Auto-creates "admin" if missing)
            try {
                SiteAdmin siteAdmin = siteAdminDao.findByUsername("admin").orElseGet(() -> {
                    SiteAdmin newAdmin = new SiteAdmin();
                    newAdmin.setUsername("admin");
                    newAdmin.setPlatFormShare(BigDecimal.ZERO);
                    return siteAdminDao.save(newAdmin);
                });

                BigDecimal currentPlatformShare = siteAdmin.getPlatFormShare() != null ? siteAdmin.getPlatFormShare() : BigDecimal.ZERO;
                siteAdmin.setPlatFormShare(currentPlatformShare.add(BigDecimal.valueOf(tenPercentOfFees)));
                siteAdminDao.save(siteAdmin);
            } catch (Exception e) {
                System.out.println("Could not update site admin share: " + e.getMessage());
            }
        }
    }

    private Student getStudent(String username) {
        return studentDao.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username + " Not Found"));
    }

    private Course getCourse(String courseId) {
        return courseDao.findById(UUID.fromString(courseId))
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
    }

    private Teacher getTeacher(String username) {
        return teacherDao.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Teacher " + username + " Not Found"));
    }

    private SiteAdmin getSiteAdmin(String username) {
        return siteAdminDao.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("SiteAdmin " + username + " Not Found"));
    }
}