package com.ediso.practice.controller.admin;

import com.ediso.practice.common.PageResult;
import com.ediso.practice.common.Result;
import com.ediso.practice.dto.BasicDTO;
import com.ediso.practice.entity.SysNotice;
import com.ediso.practice.service.NoticeService;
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
@RequestMapping("/api/admin/notices")
public class AdminNoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping
    public Result<PageResult<SysNotice>> page(@RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") long pageNum,
                                              @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(noticeService.page(keyword, pageNum, pageSize));
    }

    @PostMapping
    public Result<SysNotice> create(@Valid @RequestBody BasicDTO.NoticeSave dto) {
        dto.setId(null);
        return Result.success(noticeService.save(dto));
    }

    @PutMapping
    public Result<SysNotice> update(@Valid @RequestBody BasicDTO.NoticeSave dto) {
        return Result.success(noticeService.save(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success();
    }
}
