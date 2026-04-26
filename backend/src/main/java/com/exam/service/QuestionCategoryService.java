package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
        
        Integer newSort = category.getSort();
        if (newSort == null || newSort < 0) {
            Long maxSort = categoryMapper.selectCount(
                    new LambdaQueryWrapper<QuestionCategory>()
            );
            newSort = maxSort.intValue();
            category.setSort(newSort);
        }
        
        Long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<QuestionCategory>()
                        .eq(QuestionCategory::getSort, newSort)
        );
        
        if (count > 0) {
            categoryMapper.update(null,
                    new LambdaUpdateWrapper<QuestionCategory>()
                            .ge(QuestionCategory::getSort, newSort)
                            .setSql("sort = sort + 1")
            );
        }
        
        categoryMapper.insert(category);
        return Result.success(category, "添加成功");
    }
    
    @Transactional
    public Result<QuestionCategory> update(QuestionCategory category) {
        QuestionCategory oldCategory = categoryMapper.selectById(category.getId());
        if (oldCategory == null) {
            return Result.error("分类不存在");
        }
        
        Integer newSort = category.getSort();
        if (newSort == null || newSort < 0) {
            newSort = 0;
            category.setSort(newSort);
        }
        
        Integer oldSort = oldCategory.getSort();
        if (oldSort == null) {
            oldSort = 0;
        }
        
        if (!newSort.equals(oldSort)) {
            Long count = categoryMapper.selectCount(
                    new LambdaQueryWrapper<QuestionCategory>()
                            .eq(QuestionCategory::getSort, newSort)
                            .ne(QuestionCategory::getId, category.getId())
            );
            
            if (count > 0) {
                if (newSort < oldSort) {
                    categoryMapper.update(null,
                            new LambdaUpdateWrapper<QuestionCategory>()
                                    .ge(QuestionCategory::getSort, newSort)
                                    .lt(QuestionCategory::getSort, oldSort)
                                    .setSql("sort = sort + 1")
                    );
                } else {
                    categoryMapper.update(null,
                            new LambdaUpdateWrapper<QuestionCategory>()
                                    .gt(QuestionCategory::getSort, oldSort)
                                    .le(QuestionCategory::getSort, newSort)
                                    .setSql("sort = sort - 1")
                    );
                }
            }
        }
        
        categoryMapper.updateById(category);
        return Result.success(category, "更新成功");
    }
    
    @Transactional
    public Result<Void> delete(Long id) {
        QuestionCategory category = categoryMapper.selectById(id);
        if (category != null && category.getSort() != null) {
            categoryMapper.update(null,
                    new LambdaUpdateWrapper<QuestionCategory>()
                            .gt(QuestionCategory::getSort, category.getSort())
                            .setSql("sort = sort - 1")
            );
        }
        categoryMapper.deleteById(id);
        return Result.success();
    }
}
