package com.ediso.practice.controller.admin;

import com.ediso.practice.common.Result;
import com.ediso.practice.dto.BasicDTO;
import com.ediso.practice.entity.KnowledgePoint;
import com.ediso.practice.service.KnowledgePointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/admin/knowledge-points")
public class AdminKnowledgePointController {

    @Autowired
    private KnowledgePointService knowledgePointService;

    @GetMapping
    public Result<List<KnowledgePoint>> list(@RequestParam Long subjectId) {
        return Result.success(knowledgePointService.listBySubject(subjectId));
    }

    @GetMapping("/tree")
    public Result<List<KnowledgePoint>> tree(@RequestParam Long subjectId) {
        return Result.success(knowledgePointService.tree(subjectId));
    }

    @PostMapping
    public Result<KnowledgePoint> create(@Valid @RequestBody BasicDTO.KnowledgePointSave dto) {
        dto.setId(null);
        return Result.success(knowledgePointService.save(dto));
    }

    @PutMapping
    public Result<KnowledgePoint> update(@Valid @RequestBody BasicDTO.KnowledgePointSave dto) {
        return Result.success(knowledgePointService.save(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        knowledgePointService.delete(id);
        return Result.success();
    }
}
