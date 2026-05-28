package com.re.course_catalog.service;

import com.re.course_catalog.dto.request.CoursePatchDTO;
import com.re.course_catalog.dto.request.CourseRequestDTO;
import com.re.course_catalog.dto.response.CourseResponseDTO;
import com.re.course_catalog.entity.Course;
import com.re.course_catalog.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public Page<CourseResponseDTO> getAllCourses(Pageable pageable) {
        return courseRepository.findAll(pageable).map(this::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public CourseResponseDTO getCourseById(Long id) {
        return toResponseDTO(getCourseEntity(id));
    }

    @Transactional
    public CourseResponseDTO createCourse(CourseRequestDTO requestDTO) {
        Course course = new Course();
        course.setName(requestDTO.getName());
        course.setDescription(requestDTO.getDescription());
        course.setPrice(requestDTO.getPrice());
        course.setImageUrl(null);

        Course savedCourse = courseRepository.save(course);
        return toResponseDTO(savedCourse);
    }

    @Transactional
    public CourseResponseDTO updateCourse(Long id, CourseRequestDTO requestDTO) {
        Course course = getCourseEntity(id);
        course.setName(requestDTO.getName());
        course.setDescription(requestDTO.getDescription());
        course.setPrice(requestDTO.getPrice());

        return toResponseDTO(courseRepository.save(course));
    }

    @Transactional
    public CourseResponseDTO patchCourse(Long id, CoursePatchDTO patchDTO) {
        Course course = getCourseEntity(id);
        boolean updated = false;

        if (patchDTO.getName() != null) {
            course.setName(patchDTO.getName());
            updated = true;
        }
        if (patchDTO.getDescription() != null) {
            course.setDescription(patchDTO.getDescription());
            updated = true;
        }
        if (patchDTO.getPrice() != null) {
            course.setPrice(patchDTO.getPrice());
            updated = true;
        }

        if (!updated) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phải gửi ít nhất một trường để cập nhật");
        }

        return toResponseDTO(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = getCourseEntity(id);
        fileStorageService.deleteFile(course.getImageUrl());
        courseRepository.delete(course);
    }

    @Transactional
    public CourseResponseDTO uploadCourseImage(Long id, MultipartFile file) {
        Course course = getCourseEntity(id);
        String newImageUrl = fileStorageService.storeFile(file);

        try {
            fileStorageService.deleteFile(course.getImageUrl());
            course.setImageUrl(newImageUrl);
            return toResponseDTO(courseRepository.save(course));
        } catch (RuntimeException ex) {
            fileStorageService.deleteFile(newImageUrl);
            throw ex;
        }
    }

    @Transactional
    public void deleteCourseImage(Long id) {
        Course course = getCourseEntity(id);
        if (course.getImageUrl() == null || course.getImageUrl().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Khóa học chưa có ảnh đại diện");
        }

        fileStorageService.deleteFile(course.getImageUrl());
        course.setImageUrl(null);
        courseRepository.save(course);
    }

    private Course getCourseEntity(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khóa học với id = " + id));
    }

    private CourseResponseDTO toResponseDTO(Course course) {
        return new CourseResponseDTO(
                course.getId(),
                course.getName(),
                course.getDescription(),
                course.getPrice(),
                course.getImageUrl()
        );
    }
}

