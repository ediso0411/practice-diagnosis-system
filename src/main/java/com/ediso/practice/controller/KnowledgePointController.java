package com.ediso.practice.controller;

import com.ediso.practice.common.Result;
import com.ediso.practice.entity.KnowledgePoint;
import com.ediso.practice.service.KnowledgePointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge-points")
public class KnowledgePointController {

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
}
