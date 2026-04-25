package com.campus.market.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateLostFoundRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "描述不能为空")
    private String description;

    @NotBlank(message = "类型不能为空")
    private String type;

    private String images;
    private String contact;
    private String location;
}
