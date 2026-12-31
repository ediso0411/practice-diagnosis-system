package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ediso.practice.common.BusinessException;
import com.ediso.practice.entity.DiagnosisReport;
import com.ediso.practice.entity.KnowledgeMastery;
import com.ediso.practice.entity.KnowledgePoint;
import com.ediso.practice.entity.PracticeItem;
import com.ediso.practice.entity.PracticeRecord;
import com.ediso.practice.entity.Question;
import com.ediso.practice.entity.Subject;
import com.ediso.practice.mapper.DiagnosisReportMapper;
import com.ediso.practice.mapper.KnowledgeMasteryMapper;
import com.ediso.practice.mapper.KnowledgePointMapper;
import com.ediso.practice.mapper.PracticeItemMapper;
import com.ediso.practice.mapper.PracticeRecordMapper;
import com.ediso.practice.mapper.QuestionMapper;
import com.ediso.practice.mapper.SubjectMapper;
import com.ediso.practice.vo.DiagnosisVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学情诊断核心服务
 * <p>
 * 掌握度模型（规则版）：
 * 单次答题贡献 s = 是否正确 × 难度权重（易 1.0 / 中 1.2 / 难 1.5）
 * 时间衰减 decay = 0.5 ^ (距今天数 / 半衰期)
 * 知识点掌握度 mastery = Σ(s × decay) / Σ(难度权重 × decay) × 100
 */
@Service
public class DiagnosisService {

    @Autowired
    private PracticeRecordMapper recordMapper;
    @Autowired
    private PracticeItemMapper itemMapper;
    @Autowired
    private QuestionMapper questionMapper;
    @Autowired
    private KnowledgePointMapper kpMapper;
    @Autowired
    private SubjectMapper subjectMapper;
    @Autowired
    private KnowledgeMasteryMapper masteryMapper;
    @Autowired
    private DiagnosisReportMapper reportMapper;
    @Autowired
    private QuestionService questionService;
    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.diagnosis.half-life-days:30}")
    private double halfLifeDays;
    @Value("${app.diagnosis.weak-threshold:60}")
    private double weakThreshold;
    @Value("${app.diagnosis.recent-window:3}")
    private int recentWindow;
    @Value("${app.diagnosis.recent-accuracy-threshold:0.5}")
    private double recentAccuracyThreshold;
    @Value("${app.diagnosis.min-samples:3}")
    private int minSamples;

    /** 内部聚合对象 */
    static class Acc {
        double num;
        double den;
        int count;
        int correct;
        final List<Integer> recent = new ArrayList<>();
    }

    /** 计算结果 */
    public static class ComputeResult {
        public Long subjectId;
        public String subjectName;
        public List<DiagnosisVO.KpMasteryVO> kpList = new ArrayList<>();
        public List<DiagnosisVO.KpMasteryVO> weakPoints = new ArrayList<>();
        public Double masteryScore;
        public boolean hasData;
        public int insufficientCount;
        public String suggestion;
        public LocalDateTime periodStart;
        public LocalDateTime periodEnd;
        Map<Long, Acc> accMap = new LinkedHashMap<>();
        public List<KnowledgePoint> kps = new ArrayList<>();
    }

    /** 交卷后重算：更新掌握度表并生成诊断报告 */
    @Transactional(rollbackFor = Exception.class)
    public DiagnosisVO.Overview recalculate(Long userId, Long subjectId) {
        ComputeResult result = compute(userId, subjectId);
        LocalDateTime now = LocalDateTime.now();

        // 1. 覆盖写入知识点掌握度
        List<Long> kpIds = result.kps.stream().map(KnowledgePoint::getId).collect(Collectors.toList());
        if (!kpIds.isEmpty()) {
            masteryMapper.delete(new LambdaQueryWrapper<KnowledgeMastery>()
                    .eq(KnowledgeMastery::getUserId, userId)
                    .in(KnowledgeMastery::getKnowledgePointId, kpIds));
        }
        for (DiagnosisVO.KpMasteryVO vo : result.kpList) {
            Acc acc = result.accMap.get(vo.getKpId());
            if (acc == null || acc.count == 0) {
                continue;
            }
            KnowledgeMastery km = new KnowledgeMastery();
            km.setUserId(userId);
            km.setKnowledgePointId(vo.getKpId());
            km.setMastery(vo.getMastery());
            km.setAnswerCount(acc.count);
            km.setCorrectCount(acc.correct);
            km.setUpdateTime(now);
            masteryMapper.insert(km);
        }

        // 2. 生成诊断报告
        DiagnosisReport report = new DiagnosisReport();
        report.setUserId(userId);
        report.setSubjectId(subjectId);
        report.setMasteryScore(result.masteryScore);
        report.setWeakPoints(toJson(result.weakPoints));
        report.setSuggestion(result.suggestion);
        report.setPeriodStart(result.periodStart);
        report.setPeriodEnd(now);
        report.setCreateTime(now);
        reportMapper.insert(report);

        DiagnosisVO.Overview overview = toOverview(result);
        overview.setReportTime(now);
        return overview;
    }

    /** 实时查看诊断概览（不落库） */
    public DiagnosisVO.Overview overview(Long userId, Long subjectId) {
        ComputeResult result = compute(userId, subjectId);
        DiagnosisVO.Overview overview = toOverview(result);
        DiagnosisReport latest = reportMapper.selectOne(new LambdaQueryWrapper<DiagnosisReport>()
                .eq(DiagnosisReport::getUserId, userId)
                .eq(DiagnosisReport::getSubjectId, subjectId)
                .orderByDesc(DiagnosisReport::getCreateTime)
                .last("LIMIT 1"));
        if (latest != null) {
            overview.setReportTime(latest.getCreateTime());
        }
        return overview;
    }

    /** 薄弱知识点 ID 列表（用于推荐专项练习） */
    public List<Long> weakKnowledgePointIds(Long userId, Long subjectId) {
        ComputeResult result = compute(userId, subjectId);
        return result.weakPoints.stream().map(DiagnosisVO.KpMasteryVO::getKpId).collect(Collectors.toList());
    }

    /** 学习趋势：历次练习得分率 */
    public List<DiagnosisVO.TrendVO> trend(Long userId, Long subjectId, int limit) {
        LambdaQueryWrapper<PracticeRecord> wrapper = new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getUserId, userId)
                .eq(PracticeRecord::getStatus, "SUBMITTED")
                .eq(subjectId != null, PracticeRecord::getSubjectId, subjectId)
                .orderByDesc(PracticeRecord::getSubmitTime)
                .last("LIMIT " + Math.max(1, Math.min(limit, 100)));
        List<PracticeRecord> records = new ArrayList<>(recordMapper.selectList(wrapper));
        Collections.reverse(records);
        List<DiagnosisVO.TrendVO> list = new ArrayList<>();
        for (PracticeRecord r : records) {
            DiagnosisVO.TrendVO vo = new DiagnosisVO.TrendVO();
            vo.setSubmitTime(r.getSubmitTime());
            vo.setScore(r.getScore());
            vo.setTotalScore(r.getTotalScore());
            double rate = 0;
            if (r.getTotalScore() != null && r.getTotalScore() > 0 && r.getScore() != null) {
                rate = round1(r.getScore() / r.getTotalScore() * 100);
            }
            vo.setScoreRate(rate);
            list.add(vo);
        }
        return list;
    }

    /** 历史诊断报告 */
    public List<DiagnosisVO.ReportVO> reports(Long userId, Long subjectId) {
        List<DiagnosisReport> reports = reportMapper.selectList(new LambdaQueryWrapper<DiagnosisReport>()
                .eq(DiagnosisReport::getUserId, userId)
                .eq(subjectId != null, DiagnosisReport::getSubjectId, subjectId)
                .orderByDesc(DiagnosisReport::getCreateTime)
                .last("LIMIT 20"));
        Map<Long, String> subjectNames = new HashMap<>();
        for (Subject s : subjectMapper.selectList(null)) {
            subjectNames.put(s.getId(), s.getName());
        }
        List<DiagnosisVO.ReportVO> list = new ArrayList<>();
        for (DiagnosisReport r : reports) {
            DiagnosisVO.ReportVO vo = new DiagnosisVO.ReportVO();
            vo.setId(r.getId());
            vo.setSubjectId(r.getSubjectId());
            vo.setSubjectName(subjectNames.get(r.getSubjectId()));
            vo.setMasteryScore(r.getMasteryScore());
            vo.setSuggestion(r.getSuggestion());
            vo.setCreateTime(r.getCreateTime());
            vo.setWeakPoints(parseWeakPoints(r.getWeakPoints()));
            list.add(vo);
        }
        return list;
    }

    /**
     * 核心计算：按知识点聚合历史答题数据，计算时间衰减加权掌握度
     */
    public ComputeResult compute(Long userId, Long subjectId) {
        Subject subject = subjectMapper.selectById(subjectId);
        if (subject == null) {
            throw new BusinessException("学科不存在");
        }
        ComputeResult result = new ComputeResult();
        result.subjectId = subjectId;
        result.subjectName = subject.getName();
        List<KnowledgePoint> kps = kpMapper.selectList(new LambdaQueryWrapper<KnowledgePoint>()
                .eq(KnowledgePoint::getSubjectId, subjectId)
                .orderByAsc(KnowledgePoint::getSort)
                .orderByAsc(KnowledgePoint::getId));
        result.kps = kps;
        Map<Long, Acc> accMap = new LinkedHashMap<>();
        for (KnowledgePoint kp : kps) {
            accMap.put(kp.getId(), new Acc());
        }
        result.accMap = accMap;

        List<PracticeRecord> records = recordMapper.selectList(new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getUserId, userId)
                .eq(PracticeRecord::getSubjectId, subjectId)
                .eq(PracticeRecord::getStatus, "SUBMITTED")
                .orderByDesc(PracticeRecord::getSubmitTime));
        LocalDateTime now = LocalDateTime.now();

        if (!records.isEmpty()) {
            List<Long> recordIds = records.stream().map(PracticeRecord::getId).collect(Collectors.toList());
            List<PracticeItem> items = itemMapper.selectList(new LambdaQueryWrapper<PracticeItem>()
                    .in(PracticeItem::getRecordId, recordIds)
                    .isNotNull(PracticeItem::getIsCorrect));
            Map<Long, List<PracticeItem>> itemsByRecord = new HashMap<>();
            for (PracticeItem item : items) {
                itemsByRecord.computeIfAbsent(item.getRecordId(), k -> new ArrayList<>()).add(item);
            }
            List<Long> questionIds = items.stream().map(PracticeItem::getQuestionId).distinct().collect(Collectors.toList());
            Map<Long, Question> questions = questionService.loadQuestions(questionIds);
            Map<Long, List<Long>> kpMap = questionService.loadKpMap(questionIds);

            for (PracticeRecord record : records) {
                List<PracticeItem> recordItems = itemsByRecord.get(record.getId());
                if (recordItems == null || recordItems.isEmpty()) {
                    continue;
                }
                LocalDateTime submitTime = record.getSubmitTime() == null ? now : record.getSubmitTime();
                if (result.periodStart == null || (record.getStartTime() != null && record.getStartTime().isBefore(result.periodStart))) {
                    result.periodStart = record.getStartTime() == null ? submitTime : record.getStartTime();
                }
                double days = Math.max(0, Duration.between(submitTime, now).toMinutes() / 1440.0);
                double decay = Math.pow(0.5, days / halfLifeDays);
                for (PracticeItem item : recordItems) {
                    Question q = questions.get(item.getQuestionId());
                    if (q == null) {
                        continue;
                    }
                    List<Long> kpIds = kpMap.get(q.getId());
                    if (kpIds == null || kpIds.isEmpty()) {
                        continue;
                    }
                    double weight = difficultyWeight(q.getDifficulty());
                    boolean correct = item.getIsCorrect() != null && item.getIsCorrect() == 1;
                    for (Long kpId : kpIds) {
                        Acc acc = accMap.get(kpId);
                        if (acc == null) {
                            continue;
                        }
                        acc.num += (correct ? 1 : 0) * weight * decay;
                        acc.den += weight * decay;
                        acc.count++;
                        if (correct) {
                            acc.correct++;
                        }
                        if (acc.recent.size() < recentWindow) {
                            acc.recent.add(correct ? 1 : 0);
                        }
                    }
                }
            }
        }

        // 汇总各知识点掌握度
        double weightedSum = 0;
        double weightTotal = 0;
        boolean hasData = false;
        int insufficient = 0;
        List<DiagnosisVO.KpMasteryVO> kpList = new ArrayList<>();
        for (KnowledgePoint kp : kps) {
            Acc acc = accMap.get(kp.getId());
            DiagnosisVO.KpMasteryVO vo = new DiagnosisVO.KpMasteryVO();
            vo.setKpId(kp.getId());
            vo.setName(kp.getName());
            vo.setAnswerCount(acc == null ? 0 : acc.count);
            vo.setCorrectCount(acc == null ? 0 : acc.correct);
            if (acc == null || acc.count == 0 || acc.den <= 0) {
                vo.setMastery(null);
                vo.setStatus("INSUFFICIENT");
            } else {
                hasData = true;
                double mastery = round1(acc.num / acc.den * 100);
                vo.setMastery(mastery);
                weightedSum += mastery * acc.count;
                weightTotal += acc.count;
                double recentAccuracy = acc.recent.isEmpty() ? 0
                        : (double) acc.recent.stream().mapToInt(Integer::intValue).sum() / acc.recent.size();
                if (acc.count < minSamples) {
                    vo.setStatus("INSUFFICIENT");
                    insufficient++;
                } else if (mastery < weakThreshold || recentAccuracy < recentAccuracyThreshold) {
                    vo.setStatus("WEAK");
                } else {
                    vo.setStatus("GOOD");
                }
            }
            kpList.add(vo);
        }
        result.kpList = kpList;
        result.hasData = hasData;
        result.insufficientCount = insufficient;
        result.masteryScore = weightTotal > 0 ? round1(weightedSum / weightTotal) : null;
        result.weakPoints = kpList.stream()
                .filter(v -> "WEAK".equals(v.getStatus()))
                .sorted(Comparator.comparing(v -> v.getMastery() == null ? 0 : v.getMastery()))
                .collect(Collectors.toList());
        result.suggestion = buildSuggestion(result);
        result.periodEnd = now;
        return result;
    }

    private String buildSuggestion(ComputeResult result) {
        if (!result.hasData) {
            return "暂无练习数据，请先完成至少一次练习后再查看学情诊断。";
        }
        if (!result.weakPoints.isEmpty()) {
            String names = result.weakPoints.stream().map(DiagnosisVO.KpMasteryVO::getName)
                    .collect(Collectors.joining("】【"));
            StringBuilder sb = new StringBuilder();
            sb.append("当前薄弱知识点：【").append(names).append("】。");
            sb.append("建议先回顾相关概念与例题，再使用「推荐专项练习」针对薄弱知识点各完成 10 道题，");
            sb.append("并到错题本中重做错题，巩固后再查看掌握度变化。");
            return sb.toString();
        }
        if (result.insufficientCount > 0) {
            return "部分知识点练习样本不足（少于 " + minSamples + " 题），建议增加练习量以获得更准确的诊断结果。";
        }
        return "各知识点掌握情况良好，建议保持练习节奏，可尝试更高难度的题目巩固提升。";
    }

    private DiagnosisVO.Overview toOverview(ComputeResult result) {
        DiagnosisVO.Overview overview = new DiagnosisVO.Overview();
        overview.setSubjectId(result.subjectId);
        overview.setSubjectName(result.subjectName);
        overview.setMasteryScore(result.masteryScore);
        overview.setHasData(result.hasData);
        overview.setInsufficientCount(result.insufficientCount);
        overview.setKpList(result.kpList);
        overview.setWeakPoints(result.weakPoints);
        overview.setSuggestion(result.suggestion);
        return overview;
    }

    /** 难度权重：易 1.0 / 中 1.2 / 难 1.5 */
    private double difficultyWeight(Integer difficulty) {
        if (difficulty == null) {
            return 1.0;
        }
        if (difficulty == 3) {
            return 1.5;
        }
        if (difficulty == 2) {
            return 1.2;
        }
        return 1.0;
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<DiagnosisVO.KpMasteryVO> parseWeakPoints(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<DiagnosisVO.KpMasteryVO>>() {
            });
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
