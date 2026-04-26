package com.exam.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.dto.ExamTemplateDTO;
import com.exam.entity.ExamQuestion;
import com.exam.entity.ExamTemplate;
import com.exam.entity.Question;
import com.exam.mapper.ExamQuestionMapper;
import com.exam.mapper.ExamTemplateMapper;
import com.exam.mapper.QuestionMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamTemplateService {
    
    private final ExamTemplateMapper templateMapper;
    private final QuestionMapper questionMapper;
    private final ExamQuestionMapper examQuestionMapper;
    
    public Result<Page<ExamTemplate>> list(Integer pageNum, Integer pageSize, String keyword) {
        Page<ExamTemplate> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        
        LambdaQueryWrapper<ExamTemplate> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ExamTemplate::getName, keyword);
        }
        wrapper.orderByDesc(ExamTemplate::getCreateTime);
        
        Page<ExamTemplate> result = templateMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    public Result<ExamTemplate> getById(Long id) {
        ExamTemplate template = templateMapper.selectById(id);
        if (template == null) {
            return Result.error("试卷模板不存在");
        }
        return Result.success(template);
    }
    
    @Transactional
    public Result<ExamTemplate> add(ExamTemplateDTO dto, UserPrincipal user) {
        ExamTemplate template = new ExamTemplate();
        template.setName(dto.getName());
        template.setCategoryId(dto.getCategoryId());
        template.setDescription(dto.getDescription());
        template.setTotalScore(dto.getTotalScore());
        template.setDuration(dto.getDuration());
        template.setPassScore(dto.getPassScore());
        template.setRuleConfig(JSON.toJSONString(dto.getRules()));
        template.setCreatorId(user.getUserId());
        template.setCreatorName(user.getUsername());
        
        templateMapper.insert(template);
        return Result.success(template, "创建成功");
    }
    
    @Transactional
    public Result<ExamTemplate> update(ExamTemplateDTO dto) {
        ExamTemplate template = templateMapper.selectById(dto.getId());
        if (template == null) {
            return Result.error("试卷模板不存在");
        }
        
        template.setName(dto.getName());
        template.setCategoryId(dto.getCategoryId());
        template.setDescription(dto.getDescription());
        template.setTotalScore(dto.getTotalScore());
        template.setDuration(dto.getDuration());
        template.setPassScore(dto.getPassScore());
        if (dto.getRules() != null) {
            template.setRuleConfig(JSON.toJSONString(dto.getRules()));
        }
        
        templateMapper.updateById(template);
        return Result.success(template, "更新成功");
    }
    
    @Transactional
    public Result<Void> delete(Long id) {
        templateMapper.deleteById(id);
        return Result.success();
    }
    
    public List<Long> generateRandomQuestions(ExamTemplateDTO.RuleItem rule) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        
        if (rule.getCategoryId() != null) {
            wrapper.eq(Question::getCategoryId, rule.getCategoryId());
        }
        if (rule.getQuestionType() != null) {
            wrapper.eq(Question::getType, rule.getQuestionType());
        }
        if (rule.getDifficulty() != null) {
            wrapper.eq(Question::getDifficulty, rule.getDifficulty());
        }
        
        List<Question> questions = questionMapper.selectList(wrapper);
        
        if (CollectionUtils.isEmpty(questions)) {
            return new ArrayList<>();
        }
        
        Collections.shuffle(questions);
        
        int count = Math.min(rule.getCount(), questions.size());
        return questions.stream()
                .limit(count)
                .map(Question::getId)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void saveExamQuestions(Long examId, Long templateId, List<Long> questionIds, Map<Long, Integer> scoreMap) {
        for (int i = 0; i < questionIds.size(); i++) {
            Long questionId = questionIds.get(i);
            ExamQuestion examQuestion = new ExamQuestion();
            examQuestion.setExamId(examId);
            examQuestion.setTemplateId(templateId);
            examQuestion.setQuestionId(questionId);
            examQuestion.setQuestionOrder(i + 1);
            examQuestion.setScore(scoreMap.getOrDefault(questionId, 0));
            examQuestionMapper.insert(examQuestion);
        }
    }
}
