package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ediso.practice.common.BusinessException;
import com.ediso.practice.common.PageResult;
import com.ediso.practice.dto.PracticeDTO;
import com.ediso.practice.entity.PracticeItem;
import com.ediso.practice.entity.PracticeRecord;
import com.ediso.practice.entity.Question;
import com.ediso.practice.entity.QuestionKnowledgePoint;
import com.ediso.practice.entity.Subject;
import com.ediso.practice.entity.WrongQuestion;
import com.ediso.practice.mapper.PracticeItemMapper;
import com.ediso.practice.mapper.PracticeRecordMapper;
import com.ediso.practice.mapper.QuestionKnowledgePointMapper;
import com.ediso.practice.mapper.QuestionMapper;
import com.ediso.practice.mapper.SubjectMapper;
import com.ediso.practice.mapper.WrongQuestionMapper;
import com.ediso.practice.vo.PracticeResultVO;
import com.ediso.practice.vo.PracticeVO;
import com.ediso.practice.vo.RecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PracticeService {

    @Autowired
    private PracticeRecordMapper recordMapper;
    @Autowired
    private PracticeItemMapper itemMapper;
    @Autowired
    private QuestionMapper questionMapper;
    @Autowired
    private QuestionKnowledgePointMapper qkpMapper;
    @Autowired
    private SubjectMapper subjectMapper;
    @Autowired
    private WrongQuestionMapper wrongQuestionMapper;
    @Autowired
    private QuestionService questionService;
    @Autowired
    private DiagnosisService diagnosisService;

    @Value("${app.practice.question-score:10}")
    private double questionScore;
    @Value("${app.practice.seconds-per-question:90}")
    private int secondsPerQuestion;
    @Value("${app.practice.max-count:50}")
    private int maxCount;

    /** 开始随机练习 */
    public PracticeVO start(Long userId, PracticeDTO.Start dto) {
        Subject subject = subjectMapper.selectById(dto.getSubjectId());
        if (subject == null || subject.getStatus() == null || subject.getStatus() == 0) {
            throw new BusinessException("学科不存在或已停用");
        }
        String mode = dto.getMode();
        if (!"RANDOM".equals(mode) && !"DIAGNOSIS".equals(mode)) {
            mode = "RANDOM";
        }
        int count = Math.max(1, Math.min(dto.getCount(), maxCount));
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<Question>()
                .eq(Question::getSubjectId, dto.getSubjectId())
                .eq(Question::getStatus, 1);
        if (dto.getDifficulty() != null) {
            wrapper.eq(Question::getDifficulty, dto.getDifficulty());
        }
        if (dto.getKnowledgePointIds() != null && !dto.getKnowledgePointIds().isEmpty()) {
            List<Long> qIds = qkpMapper.selectList(new LambdaQueryWrapper<QuestionKnowledgePoint>()
                            .in(QuestionKnowledgePoint::getKnowledgePointId, dto.getKnowledgePointIds()))
                    .stream().map(QuestionKnowledgePoint::getQuestionId).distinct().collect(Collectors.toList());
            if (qIds.isEmpty()) {
                throw new BusinessException("所选知识点暂无可用题目，请调整条件");
            }
            wrapper.in(Question::getId, qIds);
        }
        List<Question> candidates = questionMapper.selectList(wrapper);
        if (candidates.isEmpty()) {
            throw new BusinessException("当前条件下暂无可用题目，请调整条件后重试");
        }
        Collections.shuffle(candidates, new Random());
        List<Question> picked = new ArrayList<>(candidates.subList(0, Math.min(count, candidates.size())));
        return createPractice(userId, dto.getSubjectId(), mode, picked);
    }

    /** 按指定题目开始练习（错题重练等） */
    public PracticeVO startWithQuestions(Long userId, Long subjectId, String mode, List<Long> questionIds) {
        Subject subject = subjectMapper.selectById(subjectId);
        if (subject == null || subject.getStatus() == null || subject.getStatus() == 0) {
            throw new BusinessException("学科不存在或已停用");
        }
        List<Question> questions = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .in(Question::getId, questionIds)
                .eq(Question::getStatus, 1));
        if (questions.isEmpty()) {
            throw new BusinessException("没有可用的题目");
        }
        Collections.shuffle(questions, new Random());
        return createPractice(userId, subjectId, mode, questions);
    }

    private PracticeVO createPractice(Long userId, Long subjectId, String mode, List<Question> questions) {
        LocalDateTime now = LocalDateTime.now();
        PracticeRecord record = new PracticeRecord();
        record.setUserId(userId);
        record.setSubjectId(subjectId);
        record.setMode(mode);
        record.setTotalCount(questions.size());
        record.setCorrectCount(0);
        record.setScore(0.0);
        record.setTotalScore(round1(questions.size() * questionScore));
        record.setDuration(questions.size() * secondsPerQuestion);
        record.setStatus("DOING");
        record.setStartTime(now);
        recordMapper.insert(record);

        List<PracticeItem> items = new ArrayList<>();
        int sort = 1;
        for (Question q : questions) {
            PracticeItem item = new PracticeItem();
            item.setRecordId(record.getId());
            item.setQuestionId(q.getId());
            item.setSort(sort++);
            itemMapper.insert(item);
            items.add(item);
        }
        Map<Long, Question> questionMap = new HashMap<>();
        for (Question q : questions) {
            questionMap.put(q.getId(), q);
        }
        return buildPracticeVO(record, items, questionMap);
    }

    /** 获取练习（断点恢复） */
    public PracticeVO getPractice(Long userId, Long recordId) {
        PracticeRecord record = getOwnedRecord(userId, recordId);
        List<PracticeItem> items = listItems(recordId);
        List<Long> qIds = items.stream().map(PracticeItem::getQuestionId).distinct().collect(Collectors.toList());
        return buildPracticeVO(record, items, questionService.loadQuestions(qIds));
    }

    /** 暂存单题答案 */
    public void saveAnswer(Long userId, Long recordId, PracticeDTO.Answer dto) {
        PracticeRecord record = getOwnedRecord(userId, recordId);
        if (!"DOING".equals(record.getStatus())) {
            throw new BusinessException("练习已提交，无法修改答案");
        }
        PracticeItem item = itemMapper.selectById(dto.getItemId());
        if (item == null || !recordId.equals(item.getRecordId())) {
            throw new BusinessException("题目项不存在");
        }
        PracticeItem update = new PracticeItem();
        update.setId(item.getId());
        update.setUserAnswer(dto.getUserAnswer());
        if (dto.getSpendTime() != null) {
            update.setSpendTime(dto.getSpendTime());
        }
        itemMapper.updateById(update);
    }

    /** 交卷（幂等：重复提交直接返回已有结果） */
    @Transactional(rollbackFor = Exception.class)
    public PracticeResultVO submit(Long userId, Long recordId) {
        PracticeRecord record = getOwnedRecord(userId, recordId);
        if ("SUBMITTED".equals(record.getStatus())) {
            return buildResult(record);
        }
        List<PracticeItem> items = listItems(recordId);
        List<Long> qIds = items.stream().map(PracticeItem::getQuestionId).distinct().collect(Collectors.toList());
        Map<Long, Question> questions = questionService.loadQuestions(qIds);
        LocalDateTime now = LocalDateTime.now();

        int correctCount = 0;
        double totalScore = 0;
        for (PracticeItem item : items) {
            Question q = questions.get(item.getQuestionId());
            if (q == null) {
                continue;
            }
            Grade grade = grade(q, item.getUserAnswer());
            PracticeItem update = new PracticeItem();
            update.setId(item.getId());
            update.setIsCorrect(grade.correct ? 1 : 0);
            update.setScore(round1(grade.score));
            itemMapper.updateById(update);

            if (grade.correct) {
                correctCount++;
            }
            totalScore += grade.score;
            if (!grade.correct) {
                recordWrong(userId, item.getQuestionId(), now);
            }
        }
        int duration = 0;
        if (record.getStartTime() != null) {
            duration = (int) Math.max(0, Duration.between(record.getStartTime(), now).getSeconds());
        }

        PracticeRecord update = new PracticeRecord();
        update.setStatus("SUBMITTED");
        update.setSubmitTime(now);
        update.setCorrectCount(correctCount);
        update.setScore(round1(totalScore));
        update.setDuration(duration);
        // 条件更新保证并发下只有一次交卷生效
        int rows = recordMapper.update(update, new LambdaUpdateWrapper<PracticeRecord>()
                .eq(PracticeRecord::getId, recordId)
                .eq(PracticeRecord::getStatus, "DOING"));
        if (rows == 0) {
            return buildResult(recordMapper.selectById(recordId));
        }
        // 触发学情诊断重算
        diagnosisService.recalculate(userId, record.getSubjectId());
        return buildResult(recordMapper.selectById(recordId));
    }

    /** 查看练习结果 */
    public PracticeResultVO result(Long userId, Long recordId) {
        PracticeRecord record = getOwnedRecord(userId, recordId);
        if (!"SUBMITTED".equals(record.getStatus())) {
            throw new BusinessException("练习尚未提交，暂无结果");
        }
        return buildResult(record);
    }

    /** 练习记录分页 */
    public PageResult<RecordVO> records(Long userId, Long subjectId, long pageNum, long pageSize) {
        LambdaQueryWrapper<PracticeRecord> wrapper = new LambdaQueryWrapper<PracticeRecord>()
                .eq(PracticeRecord::getUserId, userId)
                .eq(subjectId != null, PracticeRecord::getSubjectId, subjectId)
                .orderByDesc(PracticeRecord::getStartTime);
        Page<PracticeRecord> page = recordMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Map<Long, String> subjectNames = subjectNameMap();
        List<RecordVO> vos = new ArrayList<>();
        for (PracticeRecord r : page.getRecords()) {
            RecordVO vo = new RecordVO();
            vo.setId(r.getId());
            vo.setSubjectId(r.getSubjectId());
            vo.setSubjectName(subjectNames.get(r.getSubjectId()));
            vo.setMode(r.getMode());
            vo.setTotalCount(r.getTotalCount());
            vo.setCorrectCount(r.getCorrectCount());
            vo.setScore(r.getScore());
            vo.setTotalScore(r.getTotalScore());
            vo.setDuration(r.getDuration());
            vo.setStatus(r.getStatus());
            vo.setStartTime(r.getStartTime());
            vo.setSubmitTime(r.getSubmitTime());
            vos.add(vo);
        }
        return PageResult.of(vos, page.getTotal(), page.getCurrent(), page.getSize());
    }

    // ==================== 私有方法 ====================

    private PracticeRecord getOwnedRecord(Long userId, Long recordId) {
        PracticeRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("练习记录不存在");
        }
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问该练习记录");
        }
        return record;
    }

    private List<PracticeItem> listItems(Long recordId) {
        return itemMapper.selectList(new LambdaQueryWrapper<PracticeItem>()
                .eq(PracticeItem::getRecordId, recordId)
                .orderByAsc(PracticeItem::getSort)
                .orderByAsc(PracticeItem::getId));
    }

    private void recordWrong(Long userId, Long questionId, LocalDateTime now) {
        WrongQuestion exist = wrongQuestionMapper.selectOne(new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId)
                .eq(WrongQuestion::getQuestionId, questionId)
                .last("LIMIT 1"));
        if (exist == null) {
            WrongQuestion wq = new WrongQuestion();
            wq.setUserId(userId);
            wq.setQuestionId(questionId);
            wq.setWrongCount(1);
            wq.setMastered(0);
            wq.setLastWrongTime(now);
            wq.setCreateTime(now);
            wrongQuestionMapper.insert(wq);
        } else {
            exist.setWrongCount(exist.getWrongCount() == null ? 1 : exist.getWrongCount() + 1);
            exist.setMastered(0);
            exist.setLastWrongTime(now);
            wrongQuestionMapper.updateById(exist);
        }
    }

    private static class Grade {
        boolean correct;
        double score;

        Grade(boolean correct, double score) {
            this.correct = correct;
            this.score = score;
        }
    }

    /** 自动判分 */
    private Grade grade(Question q, String userAnswer) {
        String ans = q.getAnswer() == null ? "" : q.getAnswer().trim();
        String ua = userAnswer == null ? "" : userAnswer.trim();
        String type = q.getType() == null ? "" : q.getType();
        switch (type) {
            case "SINGLE":
            case "JUDGE": {
                boolean correct = !ua.isEmpty() && ua.equalsIgnoreCase(ans);
                return new Grade(correct, correct ? questionScore : 0);
            }
            case "MULTIPLE": {
                String correctSet = normalizeMulti(ans);
                String userSet = normalizeMulti(ua);
                if (userSet.isEmpty()) {
                    return new Grade(false, 0);
                }
                if (userSet.equals(correctSet)) {
                    return new Grade(true, questionScore);
                }
                // 漏选（用户所选均正确但未选全）得一半分，错选不得分
                if (isSubset(userSet, correctSet)) {
                    return new Grade(false, questionScore * 0.5);
                }
                return new Grade(false, 0);
            }
            case "FILL": {
                if (ua.isEmpty()) {
                    return new Grade(false, 0);
                }
                for (String accepted : ans.split("\\|")) {
                    if (ua.equalsIgnoreCase(accepted.trim())) {
                        return new Grade(true, questionScore);
                    }
                }
                return new Grade(false, 0);
            }
            default: {
                boolean correct = !ua.isEmpty() && ua.equalsIgnoreCase(ans);
                return new Grade(correct, correct ? questionScore : 0);
            }
        }
    }

    private String normalizeMulti(String raw) {
        if (raw == null) {
            return "";
        }
        char[] chars = raw.toUpperCase().replaceAll("[^A-Z]", "").toCharArray();
        Arrays.sort(chars);
        StringBuilder sb = new StringBuilder();
        for (char c : chars) {
            if (sb.length() == 0 || sb.charAt(sb.length() - 1) != c) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private boolean isSubset(String sub, String sup) {
        if (sub.isEmpty()) {
            return false;
        }
        for (char c : sub.toCharArray()) {
            if (sup.indexOf(c) < 0) {
                return false;
            }
        }
        return true;
    }

    private PracticeVO buildPracticeVO(PracticeRecord record, List<PracticeItem> items, Map<Long, Question> questions) {
        PracticeVO vo = new PracticeVO();
        vo.setRecordId(record.getId());
        vo.setSubjectId(record.getSubjectId());
        vo.setSubjectName(subjectNameMap().get(record.getSubjectId()));
        vo.setMode(record.getMode());
        vo.setStatus(record.getStatus());
        vo.setTotalCount(record.getTotalCount());
        vo.setTotalScore(record.getTotalScore());
        vo.setDuration(record.getDuration());
        vo.setStartTime(record.getStartTime());
        vo.setSubmitTime(record.getSubmitTime());
        List<PracticeVO.ItemVO> itemVOs = new ArrayList<>();
        for (PracticeItem item : items) {
            Question q = questions.get(item.getQuestionId());
            if (q == null) {
                continue;
            }
            PracticeVO.ItemVO iv = new PracticeVO.ItemVO();
            iv.setId(item.getId());
            iv.setQuestionId(item.getQuestionId());
            iv.setSort(item.getSort());
            iv.setType(q.getType());
            iv.setContent(q.getContent());
            iv.setOptions(questionService.parseOptions(q.getOptions()));
            iv.setUserAnswer(item.getUserAnswer());
            iv.setSpendTime(item.getSpendTime());
            itemVOs.add(iv);
        }
        vo.setItems(itemVOs);
        return vo;
    }

    private PracticeResultVO buildResult(PracticeRecord record) {
        List<PracticeItem> items = listItems(record.getId());
        List<Long> qIds = items.stream().map(PracticeItem::getQuestionId).distinct().collect(Collectors.toList());
        Map<Long, Question> questions = questionService.loadQuestions(qIds);
        PracticeResultVO vo = new PracticeResultVO();
        vo.setRecordId(record.getId());
        vo.setSubjectId(record.getSubjectId());
        vo.setSubjectName(subjectNameMap().get(record.getSubjectId()));
        vo.setMode(record.getMode());
        vo.setTotalCount(record.getTotalCount());
        vo.setCorrectCount(record.getCorrectCount());
        vo.setScore(record.getScore());
        vo.setTotalScore(record.getTotalScore());
        vo.setDuration(record.getDuration());
        vo.setStartTime(record.getStartTime());
        vo.setSubmitTime(record.getSubmitTime());
        List<PracticeResultVO.DetailVO> details = new ArrayList<>();
        for (PracticeItem item : items) {
            Question q = questions.get(item.getQuestionId());
            if (q == null) {
                continue;
            }
            PracticeResultVO.DetailVO d = new PracticeResultVO.DetailVO();
            d.setItemId(item.getId());
            d.setQuestionId(item.getQuestionId());
            d.setSort(item.getSort());
            d.setType(q.getType());
            d.setContent(q.getContent());
            d.setOptions(questionService.parseOptions(q.getOptions()));
            d.setUserAnswer(item.getUserAnswer());
            d.setAnswer(q.getAnswer());
            d.setIsCorrect(item.getIsCorrect());
            d.setScore(item.getScore());
            d.setAnalysis(q.getAnalysis());
            d.setSpendTime(item.getSpendTime());
            details.add(d);
        }
        vo.setDetails(details);
        return vo;
    }

    private Map<Long, String> subjectNameMap() {
        Map<Long, String> map = new HashMap<>();
        for (Subject s : subjectMapper.selectList(null)) {
            map.put(s.getId(), s.getName());
        }
        return map;
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
