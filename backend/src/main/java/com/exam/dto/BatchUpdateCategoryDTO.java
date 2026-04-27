package com.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class BatchUpdateCategoryDTO {
    
    private List<Long> ids;
    private Long categoryId;
}
