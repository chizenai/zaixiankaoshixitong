package com.exam.dto;

import lombok.Data;

@Data
public class QuestionQueryDTO {
    
    private Long categoryId;
    private Integer type;
    private Integer difficulty;
    private String keyword;
    private String knowledgePoint;
    
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
