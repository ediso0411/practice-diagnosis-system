package com.ediso.practice.controller;

import com.ediso.practice.common.Result;
import com.ediso.practice.entity.Subject;
import com.ediso.practice.service.SubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    @Autowired
    private SubjectService subjectService;

    @GetMapping
    public Result<List<Subject>> list() {
        return Result.success(subjectService.listEnabled());
    }
}
