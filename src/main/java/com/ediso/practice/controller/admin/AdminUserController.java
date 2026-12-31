package com.ediso.practice.controller.admin;

import com.ediso.practice.common.PageResult;
import com.ediso.practice.common.Result;
import com.ediso.practice.common.UserContext;
import com.ediso.practice.dto.BasicDTO;
import com.ediso.practice.service.UserService;
import com.ediso.practice.vo.AuthVO;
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
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<PageResult<AuthVO.UserVO>> page(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String role,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(defaultValue = "1") long pageNum,
                                                  @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(userService.page(keyword, role, status, pageNum, pageSize));
    }

    @PostMapping
    public Result<AuthVO.UserVO> create(@Valid @RequestBody BasicDTO.UserSave dto) {
        dto.setId(null);
        return Result.success(userService.save(dto, UserContext.getUserId()));
    }

    @PutMapping
    public Result<AuthVO.UserVO> update(@Valid @RequestBody BasicDTO.UserSave dto) {
        return Result.success(userService.save(dto, UserContext.getUserId()));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status, UserContext.getUserId());
        return Result.success();
    }

    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody BasicDTO.ResetPassword dto) {
        userService.resetPassword(id, dto.getPassword());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id, UserContext.getUserId());
        return Result.success();
    }
}
