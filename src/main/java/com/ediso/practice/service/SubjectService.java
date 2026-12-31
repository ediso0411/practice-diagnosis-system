package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ediso.practice.common.BusinessException;
import com.ediso.practice.dto.BasicDTO;
import com.ediso.practice.entity.Question;
import com.ediso.practice.entity.Subject;
import com.ediso.practice.mapper.QuestionMapper;
import com.ediso.practice.mapper.SubjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SubjectService {

    @Autowired
    private SubjectMapper subjectMapper;

    @Autowired
    private QuestionMapper questionMapper;

    /** 用户端：仅启用学科 */
    public List<Subject> listEnabled() {
        return subjectMapper.selectList(new LambdaQueryWrapper<Subject>()
                .eq(Subject::getStatus, 1)
                .orderByAsc(Subject::getSort)
                .orderByAsc(Subject::getId));
    }

    /** 管理端：全部学科 */
    public List<Subject> listAll() {
        return subjectMapper.selectList(new LambdaQueryWrapper<Subject>()
                .orderByAsc(Subject::getSort)
                .orderByAsc(Subject::getId));
    }

    public Subject save(BasicDTO.SubjectSave dto) {
        Long duplicate = subjectMapper.selectCount(new LambdaQueryWrapper<Subject>()
                .eq(Subject::getName, dto.getName().trim())
                .ne(dto.getId() != null, Subject::getId, dto.getId()));
        if (duplicate != null && duplicate > 0) {
            throw new BusinessException("学科名称已存在");
        }
        if (dto.getId() == null) {
            Subject subject = new Subject();
            subject.setName(dto.getName().trim());
            subject.setDescription(dto.getDescription());
            subject.setSort(dto.getSort() == null ? 0 : dto.getSort());
            subject.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
            subject.setCreateTime(LocalDateTime.now());
            subjectMapper.insert(subject);
            return subject;
        }
        Subject subject = subjectMapper.selectById(dto.getId());
        if (subject == null) {
            throw new BusinessException("学科不存在");
        }
        subject.setName(dto.getName().trim());
        subject.setDescription(dto.getDescription());
        if (dto.getSort() != null) {
            subject.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            subject.setStatus(dto.getStatus());
        }
        subjectMapper.updateById(subject);
        return subject;
    }

    public void delete(Long id) {
        Long count = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getSubjectId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该学科下存在题目，无法删除");
        }
        subjectMapper.deleteById(id);
    }
}
