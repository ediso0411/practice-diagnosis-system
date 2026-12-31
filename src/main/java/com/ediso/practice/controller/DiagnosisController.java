package com.ediso.practice.controller;

import com.ediso.practice.common.BusinessException;
import com.ediso.practice.common.Result;
import com.ediso.practice.common.UserContext;
import com.ediso.practice.dto.PracticeDTO;
import com.ediso.practice.service.DiagnosisService;
import com.ediso.practice.service.PracticeService;
import com.ediso.practice.vo.DiagnosisVO;
import com.ediso.practice.vo.PracticeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/diagnosis")
public class DiagnosisController {

    @Autowired
    private DiagnosisService diagnosisService;

    @Autowired
    private PracticeService practiceService;

    /** 实时学情诊断概览 */
    @GetMapping("/overview")
    public Result<DiagnosisVO.Overview> overview(@RequestParam Long subjectId) {
        return Result.success(diagnosisService.overview(UserContext.getUserId(), subjectId));
    }

    /** 重新生成诊断报告（落库） */
    @PostMapping("/generate")
    public Result<DiagnosisVO.Overview> generate(@RequestParam Long subjectId) {
        return Result.success(diagnosisService.recalculate(UserContext.getUserId(), subjectId));
    }

    /** 学习趋势 */
    @GetMapping("/trend")
    public Result<List<DiagnosisVO.TrendVO>> trend(@RequestParam(required = false) Long subjectId,
                                                   @RequestParam(defaultValue = "20") int limit) {
        return Result.success(diagnosisService.trend(UserContext.getUserId(), subjectId, limit));
    }

    /** 历史诊断报告 */
    @GetMapping("/reports")
    public Result<List<DiagnosisVO.ReportVO>> reports(@RequestParam(required = false) Long subjectId) {
        return Result.success(diagnosisService.reports(UserContext.getUserId(), subjectId));
    }

    /** 根据薄弱知识点一键生成推荐专项练习 */
    @PostMapping("/recommend-practice")
    public Result<PracticeVO> recommendPractice(@Valid @RequestBody PracticeDTO.Recommend dto) {
        Long userId = UserContext.getUserId();
        List<Long> weakIds = diagnosisService.weakKnowledgePointIds(userId, dto.getSubjectId());
        if (weakIds.isEmpty()) {
            throw new BusinessException("当前没有薄弱知识点，可先选择随机练习继续巩固");
        }
        PracticeDTO.Start start = new PracticeDTO.Start();
        start.setSubjectId(dto.getSubjectId());
        start.setKnowledgePointIds(weakIds);
        start.setCount(dto.getCount() == null ? 10 : dto.getCount());
        start.setMode("DIAGNOSIS");
        return Result.success(practiceService.start(userId, start));
    }
}
