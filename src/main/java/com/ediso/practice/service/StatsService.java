package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ediso.practice.common.PageResult;
import com.ediso.practice.entity.PracticeRecord;
import com.ediso.practice.entity.Question;
import com.ediso.practice.entity.Subject;
import com.ediso.practice.entity.SysUser;
import com.ediso.practice.mapper.PracticeRecordMapper;
import com.ediso.practice.mapper.QuestionMapper;
import com.ediso.practice.mapper.SubjectMapper;
import com.ediso.practice.mapper.SysUserMapper;
import com.ediso.practice.vo.StatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StatsService {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private QuestionMapper questionMapper;
    @Autowired
    private PracticeRecordMapper recordMapper;
    @Autowired
    private SubjectMapper subjectMapper;

    /** 平台概览 */
    public StatsVO.Overview overview() {
        StatsVO.Overview vo = new StatsVO.Overview();
        vo.setUserCount(userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, "USER")));
        vo.setQuestionCount(questionMapper.selectCount(null));
        vo.setPracticeCount(recordMapper.selectCount(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getStatus, "SUBMITTED")));

        LocalDate today = LocalDate.now();
        LocalDateTime from = today.minusDays(6).atStartOfDay();
        List<PracticeRecord> recent = recordMapper.selectList(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getStatus, "SUBMITTED")
                .ge(PracticeRecord::getSubmitTime, from));
        Map<String, Long> countByDay = new HashMap<>();
        Map<String, Set<Long>> usersByDay = new HashMap<>();
        Set<Long> activeUsers = new HashSet<>();
        for (PracticeRecord r : recent) {
            if (r.getSubmitTime() == null) {
                continue;
            }
            String day = r.getSubmitTime().toLocalDate().toString();
            countByDay.merge(day, 1L, Long::sum);
            usersByDay.computeIfAbsent(day, k -> new HashSet<>()).add(r.getUserId());
            activeUsers.add(r.getUserId());
        }
        List<StatsVO.DayTrend> trend = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            String key = day.toString();
            StatsVO.DayTrend dt = new StatsVO.DayTrend();
            dt.setDate(day.format(fmt));
            dt.setPracticeCount(countByDay.getOrDefault(key, 0L));
            dt.setActiveUsers((long) usersByDay.getOrDefault(key, new HashSet<>()).size());
            trend.add(dt);
        }
        vo.setTrend(trend);
        vo.setActiveUsers7d((long) activeUsers.size());
        return vo;
    }

    /** 题目质量分析（正确率） */
    public PageResult<StatsVO.QuestionStat> questionStats(long pageNum, long pageSize, String keyword) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Question::getContent, keyword.trim());
        }
        wrapper.orderByDesc(Question::getId);
        Page<Question> page = questionMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);

        Map<Long, Long[]> statMap = new HashMap<>();
        for (Map<String, Object> row : questionMapper.selectAnswerStats()) {
            Object qid = row.get("questionId");
            if (qid == null) {
                continue;
            }
            Long questionId = ((Number) qid).longValue();
            long answerCount = row.get("answerCount") == null ? 0 : ((Number) row.get("answerCount")).longValue();
            long correctCount = row.get("correctCount") == null ? 0 : ((Number) row.get("correctCount")).longValue();
            statMap.put(questionId, new Long[]{answerCount, correctCount});
        }
        Map<Long, String> subjectNames = new HashMap<>();
        for (Subject s : subjectMapper.selectList(null)) {
            subjectNames.put(s.getId(), s.getName());
        }
        List<StatsVO.QuestionStat> vos = new ArrayList<>();
        for (Question q : page.getRecords()) {
            StatsVO.QuestionStat vo = new StatsVO.QuestionStat();
            vo.setQuestionId(q.getId());
            vo.setContent(q.getContent());
            vo.setSubjectName(subjectNames.get(q.getSubjectId()));
            vo.setType(q.getType());
            vo.setDifficulty(q.getDifficulty());
            vo.setStatus(q.getStatus());
            Long[] stat = statMap.get(q.getId());
            long answerCount = stat == null ? 0 : stat[0];
            long correctCount = stat == null ? 0 : stat[1];
            vo.setAnswerCount(answerCount);
            vo.setCorrectCount(correctCount);
            vo.setCorrectRate(answerCount > 0 ? round1(correctCount * 100.0 / answerCount) : null);
            vos.add(vo);
        }
        return PageResult.of(vos, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /** 各学科练习分布 */
    public List<StatsVO.SubjectStat> subjectStats() {
        List<StatsVO.SubjectStat> list = new ArrayList<>();
        for (Map<String, Object> row : recordMapper.selectSubjectStats()) {
            StatsVO.SubjectStat vo = new StatsVO.SubjectStat();
            vo.setSubjectId(row.get("subjectId") == null ? null : ((Number) row.get("subjectId")).longValue());
            vo.setSubjectName(row.get("subjectName") == null ? null : String.valueOf(row.get("subjectName")));
            vo.setPracticeCount(row.get("practiceCount") == null ? 0L : ((Number) row.get("practiceCount")).longValue());
            double avg = row.get("avgScoreRate") == null ? 0 : ((Number) row.get("avgScoreRate")).doubleValue();
            vo.setAvgScoreRate(round1(avg));
            list.add(vo);
        }
        return list;
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
