package com.ediso.practice.controller.admin;

import com.ediso.practice.common.PageResult;
import com.ediso.practice.common.Result;
import com.ediso.practice.service.StatsService;
import com.ediso.practice.vo.StatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/overview")
    public Result<StatsVO.Overview> overview() {
        return Result.success(statsService.overview());
    }

    @GetMapping("/questions")
    public Result<PageResult<StatsVO.QuestionStat>> questionStats(@RequestParam(required = false) String keyword,
                                                                  @RequestParam(defaultValue = "1") long pageNum,
                                                                  @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(statsService.questionStats(pageNum, pageSize, keyword));
    }

    @GetMapping("/subjects")
    public Result<List<StatsVO.SubjectStat>> subjectStats() {
        return Result.success(statsService.subjectStats());
    }
}
