package com.re.course_catalog.repository;

import com.re.course_catalog.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
