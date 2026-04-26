package com.exam.dto;

import lombok.Data;

@Data
public class AnswerDTO {
    
    private Long examId;
    private Long questionId;
    private String userAnswer;
    private String draft;
}
