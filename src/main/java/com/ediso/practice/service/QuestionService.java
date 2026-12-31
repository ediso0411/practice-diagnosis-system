package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ediso.practice.common.BusinessException;
import com.ediso.practice.common.PageResult;
import com.ediso.practice.dto.QuestionDTO;
import com.ediso.practice.entity.KnowledgePoint;
import com.ediso.practice.entity.Question;
import com.ediso.practice.entity.QuestionKnowledgePoint;
import com.ediso.practice.entity.Subject;
import com.ediso.practice.mapper.KnowledgePointMapper;
import com.ediso.practice.mapper.QuestionKnowledgePointMapper;
import com.ediso.practice.mapper.QuestionMapper;
import com.ediso.practice.mapper.SubjectMapper;
import com.ediso.practice.vo.QuestionVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class QuestionService {

    private static final Set<String> TYPES = new LinkedHashSet<>(Arrays.asList("SINGLE", "MULTIPLE", "JUDGE", "FILL"));

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private QuestionKnowledgePointMapper qkpMapper;

    @Autowired
    private KnowledgePointMapper kpMapper;

    @Autowired
    private SubjectMapper subjectMapper;

    @Autowired
    private ObjectMapper objectMapper;

    public PageResult<QuestionVO> page(Long subjectId, Long knowledgePointId, String type, Integer difficulty,
                                       String keyword, Integer status, long pageNum, long pageSize) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(subjectId != null, Question::getSubjectId, subjectId);
        wrapper.eq(StringUtils.hasText(type), Question::getType, type);
        wrapper.eq(difficulty != null, Question::getDifficulty, difficulty);
        wrapper.eq(status != null, Question::getStatus, status);
        wrapper.like(StringUtils.hasText(keyword), Question::getContent, keyword);
        if (knowledgePointId != null) {
            List<Long> qIds = qkpMapper.selectList(new LambdaQueryWrapper<QuestionKnowledgePoint>()
                            .eq(QuestionKnowledgePoint::getKnowledgePointId, knowledgePointId))
                    .stream().map(QuestionKnowledgePoint::getQuestionId).collect(Collectors.toList());
            if (qIds.isEmpty()) {
                return PageResult.of(Collections.emptyList(), 0, pageNum, pageSize);
            }
            wrapper.in(Question::getId, qIds);
        }
        wrapper.orderByDesc(Question::getId);
        Page<Question> page = questionMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<Question> records = page.getRecords();
        List<QuestionVO> vos = toVOList(records);
        return PageResult.of(vos, page.getTotal(), page.getCurrent(), page.getSize());
    }

    public QuestionVO get(Long id) {
        Question question = questionMapper.selectById(id);
        if (question == null) {
            throw new BusinessException("题目不存在");
        }
        return toVOList(Collections.singletonList(question)).get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public QuestionVO save(QuestionDTO.Save dto, Long creatorId) {
        String type = dto.getType().trim().toUpperCase();
        if (!TYPES.contains(type)) {
            throw new BusinessException("不支持的题型");
        }
        Subject subject = subjectMapper.selectById(dto.getSubjectId());
        if (subject == null) {
            throw new BusinessException("学科不存在");
        }
        List<String> options = dto.getOptions() == null ? new ArrayList<>() : new ArrayList<>(dto.getOptions());
        String answer;
        if ("SINGLE".equals(type) || "MULTIPLE".equals(type)) {
            options.removeIf(o -> o == null || o.trim().isEmpty());
            if (options.size() < 2) {
                throw new BusinessException("选择题至少需要 2 个选项");
            }
            for (int i = 0; i < options.size(); i++) {
                options.set(i, options.get(i).trim());
            }
            answer = normalizeChoiceAnswer(dto.getAnswer(), options.size(), "MULTIPLE".equals(type));
        } else if ("JUDGE".equals(type)) {
            options = new ArrayList<>();
            String ans = dto.getAnswer().trim();
            if ("正确".equals(ans) || "T".equalsIgnoreCase(ans) || "TRUE".equalsIgnoreCase(ans)) {
                ans = "对";
            } else if ("错误".equals(ans) || "F".equalsIgnoreCase(ans) || "FALSE".equalsIgnoreCase(ans)) {
                ans = "错";
            }
            if (!"对".equals(ans) && !"错".equals(ans)) {
                throw new BusinessException("判断题答案只能为 对 或 错");
            }
            answer = ans;
        } else {
            options = new ArrayList<>();
            answer = dto.getAnswer().trim();
        }

        LocalDateTime now = LocalDateTime.now();
        Question question;
        if (dto.getId() == null) {
            question = new Question();
            question.setSubjectId(dto.getSubjectId());
            question.setType(type);
            question.setContent(dto.getContent().trim());
            question.setOptions(options.isEmpty() ? null : toJson(options));
            question.setAnswer(answer);
            question.setAnalysis(dto.getAnalysis());
            question.setDifficulty(dto.getDifficulty());
            question.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
            question.setCreatorId(creatorId);
            question.setCreateTime(now);
            question.setUpdateTime(now);
            questionMapper.insert(question);
        } else {
            question = questionMapper.selectById(dto.getId());
            if (question == null) {
                throw new BusinessException("题目不存在");
            }
            question.setSubjectId(dto.getSubjectId());
            question.setType(type);
            question.setContent(dto.getContent().trim());
            question.setOptions(options.isEmpty() ? null : toJson(options));
            question.setAnswer(answer);
            question.setAnalysis(dto.getAnalysis());
            question.setDifficulty(dto.getDifficulty());
            if (dto.getStatus() != null) {
                question.setStatus(dto.getStatus());
            }
            question.setUpdateTime(now);
            questionMapper.updateById(question);
            qkpMapper.delete(new LambdaQueryWrapper<QuestionKnowledgePoint>()
                    .eq(QuestionKnowledgePoint::getQuestionId, question.getId()));
        }
        Set<Long> kpIds = new LinkedHashSet<>(dto.getKnowledgePointIds());
        for (Long kpId : kpIds) {
            qkpMapper.insert(new QuestionKnowledgePoint(question.getId(), kpId));
        }
        return toVOList(Collections.singletonList(question)).get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        qkpMapper.delete(new LambdaQueryWrapper<QuestionKnowledgePoint>()
                .eq(QuestionKnowledgePoint::getQuestionId, id));
        questionMapper.deleteById(id);
    }

    private String normalizeChoiceAnswer(String raw, int optionCount, boolean multiple) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new BusinessException("答案不能为空");
        }
        String cleaned = raw.toUpperCase().replaceAll("[^A-Z]", "");
        if (cleaned.isEmpty()) {
            throw new BusinessException("选择题答案应为选项字母，如 A 或 ABD");
        }
        char[] chars = cleaned.toCharArray();
        Arrays.sort(chars);
        StringBuilder sb = new StringBuilder();
        for (char c : chars) {
            int index = c - 'A';
            if (index < 0 || index >= optionCount) {
                throw new BusinessException("答案超出选项范围");
            }
            if (sb.length() == 0 || sb.charAt(sb.length() - 1) != c) {
                sb.append(c);
            }
        }
        if (!multiple && sb.length() > 1) {
            throw new BusinessException("单选题答案只能有一个选项");
        }
        return sb.toString();
    }

    public List<String> parseOptions(String json) {
        if (!StringUtils.hasText(json)) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public String toJson(List<String> options) {
        try {
            return objectMapper.writeValueAsString(options);
        } catch (Exception e) {
            return "[]";
        }
    }

    public Map<Long, Question> loadQuestions(Collection<Long> ids) {
        Map<Long, Question> map = new HashMap<>();
        if (ids == null || ids.isEmpty()) {
            return map;
        }
        for (Question q : questionMapper.selectBatchIds(ids)) {
            map.put(q.getId(), q);
        }
        return map;
    }

    /** questionId -> 知识点 ID 列表 */
    public Map<Long, List<Long>> loadKpMap(Collection<Long> questionIds) {
        Map<Long, List<Long>> map = new HashMap<>();
        if (questionIds == null || questionIds.isEmpty()) {
            return map;
        }
        List<QuestionKnowledgePoint> list = qkpMapper.selectList(new LambdaQueryWrapper<QuestionKnowledgePoint>()
                .in(QuestionKnowledgePoint::getQuestionId, questionIds));
        for (QuestionKnowledgePoint qkp : list) {
            map.computeIfAbsent(qkp.getQuestionId(), k -> new ArrayList<>()).add(qkp.getKnowledgePointId());
        }
        return map;
    }

    public List<QuestionVO> toVOList(List<Question> questions) {
        List<QuestionVO> result = new ArrayList<>();
        if (questions == null || questions.isEmpty()) {
            return result;
        }
        Set<Long> subjectIds = questions.stream().map(Question::getSubjectId).filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> subjectNames = new HashMap<>();
        if (!subjectIds.isEmpty()) {
            for (Subject s : subjectMapper.selectBatchIds(subjectIds)) {
                subjectNames.put(s.getId(), s.getName());
            }
        }
        List<Long> qIds = questions.stream().map(Question::getId).collect(Collectors.toList());
        Map<Long, List<Long>> kpMap = loadKpMap(qIds);
        Set<Long> kpIds = new LinkedHashSet<>();
        kpMap.values().forEach(kpIds::addAll);
        Map<Long, String> kpNames = new HashMap<>();
        if (!kpIds.isEmpty()) {
            for (KnowledgePoint kp : kpMapper.selectBatchIds(kpIds)) {
                kpNames.put(kp.getId(), kp.getName());
            }
        }
        for (Question q : questions) {
            QuestionVO vo = new QuestionVO();
            vo.setId(q.getId());
            vo.setSubjectId(q.getSubjectId());
            vo.setSubjectName(subjectNames.get(q.getSubjectId()));
            List<Long> ids = kpMap.getOrDefault(q.getId(), new ArrayList<>());
            vo.setKnowledgePointIds(ids);
            vo.setKnowledgePointNames(ids.stream().map(id -> kpNames.getOrDefault(id, "")).collect(Collectors.toList()));
            vo.setType(q.getType());
            vo.setContent(q.getContent());
            vo.setOptions(parseOptions(q.getOptions()));
            vo.setAnswer(q.getAnswer());
            vo.setAnalysis(q.getAnalysis());
            vo.setDifficulty(q.getDifficulty());
            vo.setStatus(q.getStatus());
            vo.setCreateTime(q.getCreateTime());
            result.add(vo);
        }
        return result;
    }
}
