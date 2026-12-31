package com.ediso.practice.controller;

import com.ediso.practice.common.PageResult;
import com.ediso.practice.common.Result;
import com.ediso.practice.common.UserContext;
import com.ediso.practice.dto.PracticeDTO;
import com.ediso.practice.service.PracticeService;
import com.ediso.practice.vo.PracticeResultVO;
import com.ediso.practice.vo.PracticeVO;
import com.ediso.practice.vo.RecordVO;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/api/practice")
public class PracticeController {

    @Autowired
    private PracticeService practiceService;

    /** 开始练习（随机抽题） */
    @PostMapping("/start")
    public Result<PracticeVO> start(@Valid @RequestBody PracticeDTO.Start dto) {
        return Result.success(practiceService.start(UserContext.getUserId(), dto));
    }

    /** 我的练习记录 */
    @GetMapping("/records")
    public Result<PageResult<RecordVO>> records(@RequestParam(required = false) Long subjectId,
                                                @RequestParam(defaultValue = "1") long pageNum,
                                                @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(practiceService.records(UserContext.getUserId(), subjectId, pageNum, pageSize));
    }

    /** 获取练习（进行中可断点恢复） */
    @GetMapping("/{recordId}")
    public Result<PracticeVO> get(@PathVariable Long recordId) {
        return Result.success(practiceService.getPractice(UserContext.getUserId(), recordId));
    }

    /** 暂存单题答案 */
    @PutMapping("/{recordId}/answer")
    public Result<Void> saveAnswer(@PathVariable Long recordId, @Valid @RequestBody PracticeDTO.Answer dto) {
        practiceService.saveAnswer(UserContext.getUserId(), recordId, dto);
        return Result.success();
    }

    /** 交卷（自动判分 + 触发学情诊断） */
    @PostMapping("/{recordId}/submit")
    public Result<PracticeResultVO> submit(@PathVariable Long recordId) {
        return Result.success(practiceService.submit(UserContext.getUserId(), recordId));
    }

    /** 查看练习结果与解析 */
    @GetMapping("/{recordId}/result")
    public Result<PracticeResultVO> result(@PathVariable Long recordId) {
        return Result.success(practiceService.result(UserContext.getUserId(), recordId));
    }
}
