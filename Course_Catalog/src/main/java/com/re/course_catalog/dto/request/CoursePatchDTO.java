package com.re.course_catalog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoursePatchDTO {
    @NotBlank(message = "Tên khóa học không được để trống")
    private String name;

    private String description;

    @Positive(message = "Giá khóa học phải lớn hơn 0")
    private Double price;
}

