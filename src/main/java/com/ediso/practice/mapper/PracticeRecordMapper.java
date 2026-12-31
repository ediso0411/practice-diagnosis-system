package com.ediso.practice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ediso.practice.entity.PracticeRecord;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface PracticeRecordMapper extends BaseMapper<PracticeRecord> {

    /**
     * 各学科练习统计（仅已提交）
     */
    @Select("SELECT s.id AS subjectId, s.name AS subjectName, COUNT(pr.id) AS practiceCount, " +
            "IFNULL(AVG(pr.score / NULLIF(pr.total_score, 0) * 100), 0) AS avgScoreRate " +
            "FROM subject s LEFT JOIN practice_record pr ON pr.subject_id = s.id AND pr.status = 'SUBMITTED' " +
            "GROUP BY s.id, s.name ORDER BY s.sort ASC, s.id ASC")
    List<Map<String, Object>> selectSubjectStats();
}
