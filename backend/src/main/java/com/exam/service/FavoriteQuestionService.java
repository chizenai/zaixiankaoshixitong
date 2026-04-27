package com.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.exam.common.Result;
import com.exam.entity.FavoriteQuestion;
import com.exam.entity.Question;
import com.exam.mapper.FavoriteQuestionMapper;
import com.exam.mapper.QuestionMapper;
import com.exam.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteQuestionService {
    
    private final FavoriteQuestionMapper favoriteQuestionMapper;
    private final QuestionMapper questionMapper;
    
    @Transactional
    public Result<FavoriteQuestion> toggleFavorite(UserPrincipal user, Long questionId) {
        if (questionId == null) {
            return Result.error(400, "题目ID不能为空");
        }
        
        FavoriteQuestion exist = favoriteQuestionMapper.selectOne(
                new LambdaQueryWrapper<FavoriteQuestion>()
                        .eq(FavoriteQuestion::getUserId, user.getUserId())
                        .eq(FavoriteQuestion::getQuestionId, questionId)
        );
        
        if (exist != null) {
            favoriteQuestionMapper.deleteById(exist.getId());
            return Result.success(null, "取消收藏成功");
        } else {
            Question question = questionMapper.selectById(questionId);
            if (question == null) {
                return Result.error(3001, "题目不存在");
            }
            
            FavoriteQuestion favorite = new FavoriteQuestion();
            favorite.setUserId(user.getUserId());
            favorite.setQuestionId(questionId);
            favoriteQuestionMapper.insert(favorite);
            return Result.success(favorite, "收藏成功");
        }
    }
    
    public Result<Boolean> checkFavorite(UserPrincipal user, Long questionId) {
        if (questionId == null) {
            return Result.success(false);
        }
        
        Long count = favoriteQuestionMapper.selectCount(
                new LambdaQueryWrapper<FavoriteQuestion>()
                        .eq(FavoriteQuestion::getUserId, user.getUserId())
                        .eq(FavoriteQuestion::getQuestionId, questionId)
        );
        
        return Result.success(count != null && count > 0);
    }
    
    public Result<Page<FavoriteQuestion>> getFavoriteList(UserPrincipal user, Integer pageNum, Integer pageSize) {
        Page<FavoriteQuestion> page = new Page<>(pageNum, pageSize);
        
        Page<FavoriteQuestion> result = favoriteQuestionMapper.selectPage(page,
                new LambdaQueryWrapper<FavoriteQuestion>()
                        .eq(FavoriteQuestion::getUserId, user.getUserId())
                        .orderByDesc(FavoriteQuestion::getCreateTime)
        );
        
        if (!result.getRecords().isEmpty()) {
            List<Long> questionIds = result.getRecords().stream()
                    .map(FavoriteQuestion::getQuestionId)
                    .collect(Collectors.toList());
            
            List<Question> questions = questionMapper.selectBatchIds(questionIds);
            Map<Long, Question> questionMap = questions.stream()
                    .collect(Collectors.toMap(Question::getId, q -> q));
            
            for (FavoriteQuestion fq : result.getRecords()) {
                fq.setQuestion(questionMap.get(fq.getQuestionId()));
            }
        }
        
        return Result.success(result);
    }
    
    @Transactional
    public Result<Void> removeFavorite(UserPrincipal user, Long id) {
        FavoriteQuestion exist = favoriteQuestionMapper.selectById(id);
        if (exist == null) {
            return Result.error(404, "收藏记录不存在");
        }
        
        if (!exist.getUserId().equals(user.getUserId())) {
            return Result.error(403, "无权操作");
        }
        
        favoriteQuestionMapper.deleteById(id);
        return Result.success();
    }
    
    @Transactional
    public Result<Void> batchRemoveFavorite(UserPrincipal user, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error(400, "参数错误");
        }
        
        for (Long id : ids) {
            FavoriteQuestion exist = favoriteQuestionMapper.selectById(id);
            if (exist != null && exist.getUserId().equals(user.getUserId())) {
                favoriteQuestionMapper.deleteById(id);
            }
        }
        
        return Result.success();
    }
}
