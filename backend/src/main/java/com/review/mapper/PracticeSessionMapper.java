package com.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.review.entity.PracticeSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PracticeSessionMapper extends BaseMapper<PracticeSession> {

    @Select("SELECT * FROM practice_sessions WHERE user_id = #{userId} ORDER BY start_time DESC LIMIT #{limit}")
    List<PracticeSession> findRecentByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    /**
     * 分页查询用户历史会话
     */
    @Select("SELECT * FROM practice_sessions WHERE user_id = #{userId} AND status = 'completed' ORDER BY start_time DESC")
    IPage<PracticeSession> selectPageByUserId(Page<?> page, @Param("userId") Long userId);
}