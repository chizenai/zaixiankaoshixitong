package com.exam.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("exam_record")
public class ExamRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long examId;
    
    private Long userId;
    
    private String username;
    
    private Integer totalScore;
    
    private Integer score;
    
    private Integer correctCount;
    
    private Integer wrongCount;
    
    private Integer status;
    
    private LocalDateTime startTime;
    
    private LocalDateTime submitTime;
    
    private Integer duration;
    
    private Integer isPassed;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
