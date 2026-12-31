package com.ediso.practice.controller;

import com.ediso.practice.common.PageResult;
import com.ediso.practice.common.Result;
import com.ediso.practice.common.UserContext;
import com.ediso.practice.dto.PracticeDTO;
import com.ediso.practice.service.WrongQuestionService;
import com.ediso.practice.vo.PracticeVO;
import com.ediso.practice.vo.WrongQuestionVO;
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
@RequestMapping("/api/wrong-questions")
public class WrongQuestionController {

    @Autowired
    private WrongQuestionService wrongQuestionService;

    @GetMapping
    public Result<PageResult<WrongQuestionVO>> page(@RequestParam(required = false) Long subjectId,
                                                    @RequestParam(required = false) Integer mastered,
                                                    @RequestParam(defaultValue = "1") long pageNum,
                                                    @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(wrongQuestionService.page(UserContext.getUserId(), subjectId, mastered, pageNum, pageSize));
    }

    /** 标记掌握/取消掌握 */
    @PutMapping("/{id}/master")
    public Result<Void> master(@PathVariable Long id, @RequestParam Integer mastered) {
        wrongQuestionService.master(UserContext.getUserId(), id, mastered);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        wrongQuestionService.delete(UserContext.getUserId(), id);
        return Result.success();
    }

    /** 错题重练 */
    @PostMapping("/practice")
    public Result<PracticeVO> practice(@Valid @RequestBody PracticeDTO.WrongPractice dto) {
        return Result.success(wrongQuestionService.practice(UserContext.getUserId(), dto));
    }
}
