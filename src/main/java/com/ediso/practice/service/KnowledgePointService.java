package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ediso.practice.common.BusinessException;
import com.ediso.practice.dto.BasicDTO;
import com.ediso.practice.entity.KnowledgePoint;
import com.ediso.practice.entity.QuestionKnowledgePoint;
import com.ediso.practice.mapper.KnowledgePointMapper;
import com.ediso.practice.mapper.QuestionKnowledgePointMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KnowledgePointService {

    @Autowired
    private KnowledgePointMapper kpMapper;

    @Autowired
    private QuestionKnowledgePointMapper qkpMapper;

    public List<KnowledgePoint> listBySubject(Long subjectId) {
        return kpMapper.selectList(new LambdaQueryWrapper<KnowledgePoint>()
                .eq(KnowledgePoint::getSubjectId, subjectId)
                .orderByAsc(KnowledgePoint::getSort)
                .orderByAsc(KnowledgePoint::getId));
    }

    /** 构建知识点树 */
    public List<KnowledgePoint> tree(Long subjectId) {
        List<KnowledgePoint> all = listBySubject(subjectId);
        Map<Long, KnowledgePoint> map = new HashMap<>();
        for (KnowledgePoint kp : all) {
            kp.setChildren(new ArrayList<>());
            map.put(kp.getId(), kp);
        }
        List<KnowledgePoint> roots = new ArrayList<>();
        for (KnowledgePoint kp : all) {
            Long parentId = kp.getParentId();
            if (parentId == null || parentId == 0L || !map.containsKey(parentId)) {
                roots.add(kp);
            } else {
                map.get(parentId).getChildren().add(kp);
            }
        }
        roots.sort(Comparator.comparing(k -> k.getSort() == null ? 0 : k.getSort()));
        return roots;
    }

    public KnowledgePoint save(BasicDTO.KnowledgePointSave dto) {
        Long parentId = dto.getParentId() == null ? 0L : dto.getParentId();
        if (parentId != 0L) {
            KnowledgePoint parent = kpMapper.selectById(parentId);
            if (parent == null || !parent.getSubjectId().equals(dto.getSubjectId())) {
                throw new BusinessException("父级知识点不存在");
            }
            if (dto.getId() != null && dto.getId().equals(parentId)) {
                throw new BusinessException("父级知识点不能是自己");
            }
        }
        if (dto.getId() == null) {
            KnowledgePoint kp = new KnowledgePoint();
            kp.setSubjectId(dto.getSubjectId());
            kp.setParentId(parentId);
            kp.setName(dto.getName().trim());
            kp.setDescription(dto.getDescription());
            kp.setSort(dto.getSort() == null ? 0 : dto.getSort());
            kp.setCreateTime(LocalDateTime.now());
            kpMapper.insert(kp);
            return kp;
        }
        KnowledgePoint kp = kpMapper.selectById(dto.getId());
        if (kp == null) {
            throw new BusinessException("知识点不存在");
        }
        kp.setSubjectId(dto.getSubjectId());
        kp.setParentId(parentId);
        kp.setName(dto.getName().trim());
        kp.setDescription(dto.getDescription());
        if (dto.getSort() != null) {
            kp.setSort(dto.getSort());
        }
        kpMapper.updateById(kp);
        return kp;
    }

    public void delete(Long id) {
        Long children = kpMapper.selectCount(new LambdaQueryWrapper<KnowledgePoint>().eq(KnowledgePoint::getParentId, id));
        if (children != null && children > 0) {
            throw new BusinessException("请先删除子知识点");
        }
        Long used = qkpMapper.selectCount(new LambdaQueryWrapper<QuestionKnowledgePoint>()
                .eq(QuestionKnowledgePoint::getKnowledgePointId, id));
        if (used != null && used > 0) {
            throw new BusinessException("该知识点已被题目使用，无法删除");
        }
        kpMapper.deleteById(id);
    }

    /** 获取某学科全部知识点 ID */
    public List<Long> listIdsBySubject(Long subjectId) {
        return listBySubject(subjectId).stream().map(KnowledgePoint::getId).collect(Collectors.toList());
    }
}
