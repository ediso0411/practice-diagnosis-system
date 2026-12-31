package com.ediso.practice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ediso.practice.entity.Question;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 已提交练习中各题的正确率统计
     */
    @Select("SELECT pi.question_id AS questionId, COUNT(*) AS answerCount, SUM(pi.is_correct) AS correctCount " +
            "FROM practice_item pi JOIN practice_record pr ON pi.record_id = pr.id " +
            "WHERE pr.status = 'SUBMITTED' AND pi.is_correct IS NOT NULL " +
            "GROUP BY pi.question_id")
    List<Map<String, Object>> selectAnswerStats();
}
