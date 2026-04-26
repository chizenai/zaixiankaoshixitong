package com.exam.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.dto.ExamTemplateDTO;
import com.exam.entity.Exam;
import com.exam.entity.ExamQuestion;
import com.exam.entity.ExamTemplate;
import com.exam.entity.Question;
import com.exam.mapper.ExamMapper;
import com.exam.mapper.ExamQuestionMapper;
import com.exam.mapper.ExamTemplateMapper;
import com.exam.mapper.QuestionMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamService {
    
    private final ExamMapper examMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final ExamTemplateMapper templateMapper;
    private final QuestionMapper questionMapper;
    private final ExamTemplateService templateService;
    
    public Result<Page<Exam>> list(Integer pageNum, Integer pageSize, String keyword, UserPrincipal user) {
        Page<Exam> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        
        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Exam::getName, keyword);
        }
        
        if (user.isStudent()) {
            wrapper.eq(Exam::getStatus, 1)
                    .le(Exam::getStartTime, LocalDateTime.now())
                    .ge(Exam::getEndTime, LocalDateTime.now());
        }
        
        wrapper.orderByDesc(Exam::getCreateTime);
        
        Page<Exam> result = examMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    public Result<Exam> getById(Long id) {
        Exam exam = examMapper.selectById(id);
        if (exam == null) {
            return Result.error(4001, "考试不存在");
        }
        return Result.success(exam);
    }
    
    @Transactional
    public Result<Exam> create(Exam exam, UserPrincipal user) {
        exam.setCreatorId(user.getUserId());
        exam.setCreatorName(user.getUsername());
        exam.setStatus(0);
        
        examMapper.insert(exam);
        return Result.success(exam, "创建成功");
    }
    
    @Transactional
    public Result<Exam> createFromTemplate(Long templateId, Exam exam, UserPrincipal user) {
        ExamTemplate template = templateMapper.selectById(templateId);
        if (template == null) {
            return Result.error("试卷模板不存在");
        }
        
        exam.setTemplateId(templateId);
        exam.setTotalScore(template.getTotalScore());
        exam.setDuration(template.getDuration());
        exam.setPassScore(template.getPassScore());
        exam.setCreatorId(user.getUserId());
        exam.setCreatorName(user.getUsername());
        exam.setStatus(0);
        
        examMapper.insert(exam);
        
        List<ExamTemplateDTO.RuleItem> rules = JSON.parseArray(
                template.getRuleConfig(), 
                ExamTemplateDTO.RuleItem.class
        );
        
        if (!CollectionUtils.isEmpty(rules)) {
            Map<Long, Integer> scoreMap = new HashMap<>();
            List<Long> allQuestionIds = new ArrayList<>();
            
            for (ExamTemplateDTO.RuleItem rule : rules) {
                List<Long> questionIds = templateService.generateRandomQuestions(rule);
                for (Long qid : questionIds) {
                    scoreMap.put(qid, rule.getScorePerQuestion());
                }
                allQuestionIds.addAll(questionIds);
            }
            
            templateService.saveExamQuestions(exam.getId(), templateId, allQuestionIds, scoreMap);
        }
        
        return Result.success(exam, "创建成功");
    }
    
    @Transactional
    public Result<Exam> update(Exam exam) {
        examMapper.updateById(exam);
        return Result.success(exam, "更新成功");
    }
    
    @Transactional
    public Result<Void> publish(Long examId) {
        Exam exam = examMapper.selectById(examId);
        if (exam == null) {
            return Result.error(4001, "考试不存在");
        }
        exam.setStatus(1);
        examMapper.updateById(exam);
        return Result.success();
    }
    
    @Transactional
    public Result<Void> delete(Long id) {
        examMapper.deleteById(id);
        return Result.success();
    }
    
    public List<ExamQuestion> getExamQuestions(Long examId) {
        return examQuestionMapper.selectList(
                new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, examId)
                        .orderByAsc(ExamQuestion::getQuestionOrder)
        );
    }
    
    public List<Question> getQuestionsWithDetail(Long examId) {
        List<ExamQuestion> examQuestions = getExamQuestions(examId);
        if (CollectionUtils.isEmpty(examQuestions)) {
            return new ArrayList<>();
        }
        
        List<Long> questionIds = examQuestions.stream()
                .map(ExamQuestion::getQuestionId)
                .collect(Collectors.toList());
        
        Map<Long, Integer> scoreMap = examQuestions.stream()
                .collect(Collectors.toMap(ExamQuestion::getQuestionId, ExamQuestion::getScore));
        
        Map<Long, Integer> orderMap = examQuestions.stream()
                .collect(Collectors.toMap(ExamQuestion::getQuestionId, ExamQuestion::getQuestionOrder));
        
        List<Question> questions = questionMapper.selectBatchIds(questionIds);
        
        questions.sort(Comparator.comparing(q -> orderMap.getOrDefault(q.getId(), 0)));
        
        return questions;
    }
}
