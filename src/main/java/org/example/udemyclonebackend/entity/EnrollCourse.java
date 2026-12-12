package org.example.udemyclonebackend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Setter
@Getter
@NoArgsConstructor
public class EnrollCourse extends IdClass {
    @ManyToOne
    private Student student;
    @ManyToOne
    private Course course;
    private LocalDate enrollDate= LocalDate.now();
    private boolean isCompleted;
    private double rating;

}
