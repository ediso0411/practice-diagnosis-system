package com.ediso.practice.controller.admin;

import com.ediso.practice.common.PageResult;
import com.ediso.practice.common.Result;
import com.ediso.practice.common.UserContext;
import com.ediso.practice.dto.QuestionDTO;
import com.ediso.practice.service.QuestionService;
import com.ediso.practice.vo.QuestionVO;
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

@RestController
@RequestMapping("/api/admin/questions")
public class AdminQuestionController {

    @Autowired
    private QuestionService questionService;

    @GetMapping
    public Result<PageResult<QuestionVO>> page(@RequestParam(required = false) Long subjectId,
                                               @RequestParam(required = false) Long knowledgePointId,
                                               @RequestParam(required = false) String type,
                                               @RequestParam(required = false) Integer difficulty,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Integer status,
                                               @RequestParam(defaultValue = "1") long pageNum,
                                               @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(questionService.page(subjectId, knowledgePointId, type, difficulty, keyword, status, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<QuestionVO> get(@PathVariable Long id) {
        return Result.success(questionService.get(id));
    }

    @PostMapping
    public Result<QuestionVO> create(@Valid @RequestBody QuestionDTO.Save dto) {
        dto.setId(null);
        return Result.success(questionService.save(dto, UserContext.getUserId()));
    }

    @PutMapping
    public Result<QuestionVO> update(@Valid @RequestBody QuestionDTO.Save dto) {
        return Result.success(questionService.save(dto, UserContext.getUserId()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        questionService.delete(id);
        return Result.success();
    }
}
