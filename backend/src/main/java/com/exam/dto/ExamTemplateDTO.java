package com.exam.dto;

import lombok.Data;

import java.util.List;

@Data
public class ExamTemplateDTO {
    
    private Long id;
    private String name;
    private Long categoryId;
    private String description;
    private Integer totalScore;
    private Integer duration;
    private Integer passScore;
    
    private List<RuleItem> rules;
    
    @Data
    public static class RuleItem {
        private Long categoryId;
        private Integer questionType;
        private Integer difficulty;
        private Integer count;
        private Integer scorePerQuestion;
    }
}
