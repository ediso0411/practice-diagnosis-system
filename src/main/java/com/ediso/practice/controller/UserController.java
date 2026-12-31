package com.ediso.practice.controller;

import com.ediso.practice.common.Result;
import com.ediso.practice.common.UserContext;
import com.ediso.practice.dto.AuthDTO;
import com.ediso.practice.service.UserService;
import com.ediso.practice.vo.AuthVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public Result<AuthVO.UserVO> profile() {
        return Result.success(userService.getProfile(UserContext.getUserId()));
    }

    @PutMapping("/profile")
    public Result<AuthVO.UserVO> updateProfile(@Valid @RequestBody AuthDTO.UpdateProfile dto) {
        return Result.success(userService.updateProfile(UserContext.getUserId(), dto));
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@Valid @RequestBody AuthDTO.UpdatePassword dto) {
        userService.updatePassword(UserContext.getUserId(), dto);
        return Result.success();
    }
}
