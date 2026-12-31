package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ediso.practice.common.BusinessException;
import com.ediso.practice.common.PageResult;
import com.ediso.practice.dto.PracticeDTO;
import com.ediso.practice.entity.Question;
import com.ediso.practice.entity.Subject;
import com.ediso.practice.entity.WrongQuestion;
import com.ediso.practice.mapper.QuestionMapper;
import com.ediso.practice.mapper.SubjectMapper;
import com.ediso.practice.mapper.WrongQuestionMapper;
import com.ediso.practice.vo.PracticeVO;
import com.ediso.practice.vo.WrongQuestionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WrongQuestionService {

    @Autowired
    private WrongQuestionMapper wrongQuestionMapper;
    @Autowired
    private QuestionMapper questionMapper;
    @Autowired
    private SubjectMapper subjectMapper;
    @Autowired
    private QuestionService questionService;
    @Autowired
    private PracticeService practiceService;

    public PageResult<WrongQuestionVO> page(Long userId, Long subjectId, Integer mastered, long pageNum, long pageSize) {
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId)
                .eq(mastered != null, WrongQuestion::getMastered, mastered)
                .orderByDesc(WrongQuestion::getLastWrongTime);
        if (subjectId != null) {
            List<Long> qIds = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                            .eq(Question::getSubjectId, subjectId))
                    .stream().map(Question::getId).collect(Collectors.toList());
            if (qIds.isEmpty()) {
                return PageResult.of(java.util.Collections.emptyList(), 0, pageNum, pageSize);
            }
            wrapper.in(WrongQuestion::getQuestionId, qIds);
        }
        Page<WrongQuestion> page = wrongQuestionMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<WrongQuestion> records = page.getRecords();
        List<WrongQuestionVO> vos = new ArrayList<>();
        if (!records.isEmpty()) {
            List<Long> qIds = records.stream().map(WrongQuestion::getQuestionId).distinct().collect(Collectors.toList());
            Map<Long, Question> questions = questionService.loadQuestions(qIds);
            Map<Long, String> subjectNames = new HashMap<>();
            for (Subject s : subjectMapper.selectList(null)) {
                subjectNames.put(s.getId(), s.getName());
            }
            for (WrongQuestion wq : records) {
                Question q = questions.get(wq.getQuestionId());
                if (q == null) {
                    continue;
                }
                WrongQuestionVO vo = new WrongQuestionVO();
                vo.setId(wq.getId());
                vo.setQuestionId(wq.getQuestionId());
                vo.setSubjectId(q.getSubjectId());
                vo.setSubjectName(subjectNames.get(q.getSubjectId()));
                vo.setType(q.getType());
                vo.setContent(q.getContent());
                vo.setOptions(questionService.parseOptions(q.getOptions()));
                vo.setAnswer(q.getAnswer());
                vo.setAnalysis(q.getAnalysis());
                vo.setDifficulty(q.getDifficulty());
                vo.setWrongCount(wq.getWrongCount());
                vo.setMastered(wq.getMastered());
                vo.setLastWrongTime(wq.getLastWrongTime());
                vos.add(vo);
            }
        }
        return PageResult.of(vos, page.getTotal(), page.getCurrent(), page.getSize());
    }

    public void master(Long userId, Long id, Integer mastered) {
        WrongQuestion wq = getOwned(userId, id);
        wq.setMastered(mastered == null || mastered == 0 ? 0 : 1);
        wrongQuestionMapper.updateById(wq);
    }

    public void delete(Long userId, Long id) {
        getOwned(userId, id);
        wrongQuestionMapper.deleteById(id);
    }

    /** 错题重练：抽取未掌握错题生成练习 */
    public PracticeVO practice(Long userId, PracticeDTO.WrongPractice dto) {
        List<Long> subjectQuestionIds = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                        .eq(Question::getSubjectId, dto.getSubjectId())
                        .eq(Question::getStatus, 1))
                .stream().map(Question::getId).collect(Collectors.toList());
        if (subjectQuestionIds.isEmpty()) {
            throw new BusinessException("该学科暂无可用题目");
        }
        int count = dto.getCount() == null ? 10 : dto.getCount();
        List<WrongQuestion> wrongs = wrongQuestionMapper.selectList(new LambdaQueryWrapper<WrongQuestion>()
                .eq(WrongQuestion::getUserId, userId)
                .eq(WrongQuestion::getMastered, 0)
                .in(WrongQuestion::getQuestionId, subjectQuestionIds)
                .orderByDesc(WrongQuestion::getLastWrongTime)
                .last("LIMIT " + Math.max(1, Math.min(count, 50))));
        if (wrongs.isEmpty()) {
            throw new BusinessException("错题本中暂无该学科的未掌握错题");
        }
        List<Long> qIds = wrongs.stream().map(WrongQuestion::getQuestionId).collect(Collectors.toList());
        return practiceService.startWithQuestions(userId, dto.getSubjectId(), "WRONG", qIds);
    }

    private WrongQuestion getOwned(Long userId, Long id) {
        WrongQuestion wq = wrongQuestionMapper.selectById(id);
        if (wq == null) {
            throw new BusinessException("错题记录不存在");
        }
        if (!wq.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作该错题");
        }
        return wq;
    }
}
