package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.exam.common.Result;
import com.exam.entity.QuestionCategory;
import com.exam.mapper.QuestionCategoryMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionCategoryService {
    
    private final QuestionCategoryMapper categoryMapper;
    
    public Result<List<QuestionCategory>> list() {
        List<QuestionCategory> list = categoryMapper.selectList(
                new LambdaQueryWrapper<QuestionCategory>()
                        .orderByAsc(QuestionCategory::getSort)
                        .orderByDesc(QuestionCategory::getCreateTime)
        );
        return Result.success(list);
    }
    
    @Transactional
    public Result<QuestionCategory> add(QuestionCategory category, UserPrincipal user) {
        category.setCreatorId(user.getUserId());
        categoryMapper.insert(category);
        return Result.success(category, "添加成功");
    }
    
    @Transactional
    public Result<QuestionCategory> update(QuestionCategory category) {
        categoryMapper.updateById(category);
        return Result.success(category, "更新成功");
    }
    
    @Transactional
    public Result<Void> delete(Long id) {
        categoryMapper.deleteById(id);
        return Result.success();
    }
}
