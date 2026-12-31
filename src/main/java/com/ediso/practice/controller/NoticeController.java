package com.ediso.practice.controller;

import com.ediso.practice.common.Result;
import com.ediso.practice.entity.SysNotice;
import com.ediso.practice.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping
    public Result<List<SysNotice>> list() {
        return Result.success(noticeService.listPublished());
    }
}
