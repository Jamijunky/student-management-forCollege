package com.example.it30.studentmanagement.repository;

import com.example.it30.studentmanagement.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Integer> {
}
