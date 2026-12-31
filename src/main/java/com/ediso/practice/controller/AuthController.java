package com.ediso.practice.controller;

import com.ediso.practice.common.Result;
import com.ediso.practice.common.UserContext;
import com.ediso.practice.dto.AuthDTO;
import com.ediso.practice.service.AuthService;
import com.ediso.practice.vo.AuthVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public Result<AuthVO.UserVO> register(@Valid @RequestBody AuthDTO.Register dto) {
        return Result.success(authService.register(dto));
    }

    @PostMapping("/login")
    public Result<AuthVO.LoginVO> login(@Valid @RequestBody AuthDTO.Login dto) {
        return Result.success(authService.login(dto));
    }

    @GetMapping("/me")
    public Result<AuthVO.UserVO> me() {
        return Result.success(authService.me(UserContext.getUserId()));
    }
}
