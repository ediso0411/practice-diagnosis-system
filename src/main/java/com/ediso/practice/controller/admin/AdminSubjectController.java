package com.ediso.practice.controller.admin;

import com.ediso.practice.common.Result;
import com.ediso.practice.dto.BasicDTO;
import com.ediso.practice.entity.Subject;
import com.ediso.practice.service.SubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/admin/subjects")
public class AdminSubjectController {

    @Autowired
    private SubjectService subjectService;

    @GetMapping
    public Result<List<Subject>> list() {
        return Result.success(subjectService.listAll());
    }

    @PostMapping
    public Result<Subject> create(@Valid @RequestBody BasicDTO.SubjectSave dto) {
        dto.setId(null);
        return Result.success(subjectService.save(dto));
    }

    @PutMapping
    public Result<Subject> update(@Valid @RequestBody BasicDTO.SubjectSave dto) {
        return Result.success(subjectService.save(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        subjectService.delete(id);
        return Result.success();
    }
}
