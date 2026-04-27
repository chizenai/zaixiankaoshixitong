package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.dto.QuestionQueryDTO;
import com.exam.entity.Question;
import com.exam.entity.QuestionCategory;
import com.exam.exception.BusinessException;
import com.exam.mapper.QuestionCategoryMapper;
import com.exam.mapper.QuestionMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {
    
    private final QuestionMapper questionMapper;
    private final QuestionCategoryMapper categoryMapper;
    
    public Result<Page<Question>> list(QuestionQueryDTO queryDTO, UserPrincipal user) {
        Page<Question> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(Question::getCategoryId, queryDTO.getCategoryId());
        }
        
        if (queryDTO.getType() != null) {
            wrapper.eq(Question::getType, queryDTO.getType());
        }
        
        if (queryDTO.getDifficulty() != null) {
            wrapper.eq(Question::getDifficulty, queryDTO.getDifficulty());
        }
        
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            String keyword = queryDTO.getKeyword();
            wrapper.and(w -> w
                .like(Question::getTitle, keyword)
                .or().like(Question::getOptions, keyword)
                .or().like(Question::getKnowledgePoint, keyword)
            );
        }
        
        if (StringUtils.hasText(queryDTO.getKnowledgePoint())) {
            wrapper.like(Question::getKnowledgePoint, queryDTO.getKnowledgePoint());
        }
        
        if (!user.isAdmin()) {
            wrapper.eq(Question::getCreatorId, user.getUserId());
        }
        
        wrapper.orderByDesc(Question::getCreateTime);
        
        Page<Question> result = questionMapper.selectPage(page, wrapper);
        return Result.success(result);
    }
    
    public Result<Question> getById(Long id) {
        Question question = questionMapper.selectById(id);
        if (question == null) {
            return Result.error(3001, "题目不存在");
        }
        return Result.success(question);
    }
    
    @Transactional
    public Result<Question> add(Question question, UserPrincipal user) {
        question.setCreatorId(user.getUserId());
        question.setCreatorName(user.getUsername());
        
        if (question.getCategoryId() != null) {
            QuestionCategory category = categoryMapper.selectById(question.getCategoryId());
            if (category != null) {
                question.setCategoryName(category.getName());
            }
        }
        
        questionMapper.insert(question);
        return Result.success(question, "添加成功");
    }
    
    @Transactional
    public Result<Question> update(Question question) {
        Question exist = questionMapper.selectById(question.getId());
        if (exist == null) {
            return Result.error(3001, "题目不存在");
        }
        
        if (question.getCategoryId() != null && !question.getCategoryId().equals(exist.getCategoryId())) {
            QuestionCategory category = categoryMapper.selectById(question.getCategoryId());
            if (category != null) {
                question.setCategoryName(category.getName());
            }
        }
        
        questionMapper.updateById(question);
        return Result.success(question, "更新成功");
    }
    
    @Transactional
    public Result<Void> delete(Long id) {
        Question exist = questionMapper.selectById(id);
        if (exist == null) {
            return Result.error(3001, "题目不存在");
        }
        
        questionMapper.deleteById(id);
        return Result.success();
    }
    
    @Transactional
    public Result<Void> batchDelete(List<Long> ids) {
        questionMapper.deleteBatchIds(ids);
        return Result.success();
    }
    
    @Transactional
    public Result<Void> batchUpdateCategory(List<Long> ids, Long categoryId) {
        if (ids == null || ids.isEmpty() || categoryId == null) {
            return Result.error(400, "参数错误");
        }
        
        QuestionCategory category = categoryMapper.selectById(categoryId);
        if (category == null) {
            return Result.error(3002, "分类不存在");
        }
        
        Question update = new Question();
        update.setCategoryId(categoryId);
        update.setCategoryName(category.getName());
        
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Question::getId, ids);
        
        questionMapper.update(update, wrapper);
        return Result.success();
    }
    
    public List<Question> getQuestionsByIds(List<Long> ids) {
        return questionMapper.selectBatchIds(ids);
    }
}
