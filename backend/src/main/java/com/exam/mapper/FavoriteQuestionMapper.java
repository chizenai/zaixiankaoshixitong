package com.exam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.entity.FavoriteQuestion;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteQuestionMapper extends BaseMapper<FavoriteQuestion> {
}
