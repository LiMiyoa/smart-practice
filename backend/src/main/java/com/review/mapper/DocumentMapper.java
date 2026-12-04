package com.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.review.entity.Document;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface DocumentMapper extends BaseMapper<Document> {

    /**
     * 获取所有已导入的科目列表
     */
    @Select("SELECT DISTINCT subject FROM documents WHERE subject IS NOT NULL AND subject != '' ORDER BY subject")
    List<String> getDistinctSubjects();
}