package com.exam.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("answer_record")
public class AnswerRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long examRecordId;
    
    private Long examId;
    
    private Long userId;
    
    private Long questionId;
    
    private String userAnswer;
    
    private String correctAnswer;
    
    private Integer score;
    
    private Integer userScore;
    
    private Integer isCorrect;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
