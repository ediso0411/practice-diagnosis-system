package com.ediso.practice.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ediso.practice.common.PageResult;
import com.ediso.practice.common.Result;
import com.ediso.practice.entity.SysLog;
import com.ediso.practice.mapper.SysLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/logs")
public class AdminLogController {

    @Autowired
    private SysLogMapper sysLogMapper;

    @GetMapping
    public Result<PageResult<SysLog>> page(@RequestParam(required = false) Long userId,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(defaultValue = "1") long pageNum,
                                           @RequestParam(defaultValue = "10") long pageSize) {
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, SysLog::getUserId, userId);
        wrapper.like(StringUtils.hasText(keyword), SysLog::getOperation, keyword);
        wrapper.orderByDesc(SysLog::getId);
        Page<SysLog> page = sysLogMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(PageResult.of(page));
    }
}
