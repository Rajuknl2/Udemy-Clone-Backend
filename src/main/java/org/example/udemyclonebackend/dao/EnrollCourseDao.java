
        package org.example.udemyclonebackend.dao;

import org.example.udemyclonebackend.course.dto.CourseInfoDto;
import org.example.udemyclonebackend.entity.EnrollCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnrollCourseDao extends JpaRepository<EnrollCourse, UUID> {

    @Query("""
            SELECT e
            FROM EnrollCourse e
            WHERE e.student.username = :username
            AND e.course.id = :courseId
            """)
    Optional<EnrollCourse> findByStudentNameAndCourseId(
            @Param("username") String username,
            @Param("courseId") UUID courseId
    );


    @Query("""
            SELECT new org.example.udemyclonebackend.course.dto.CourseInfoDto(
                ec.course.id,
                ec.course.title,
                ec.course.description,
                ec.course.fees,
                ec.course.image,
                ec.course.teacher.username,
                ec.course.category.categoryName
            )
            FROM EnrollCourse ec
            WHERE ec.student.username = :username
            """)
    List<CourseInfoDto> findAllEnrollCoursesByStudent(
            @Param("username") String username
    );
}
