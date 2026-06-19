package com.qidian.user.controller;

import com.qidian.common.constant.AuthConstant;
import com.qidian.common.dto.*;
import com.qidian.common.utils.JwtUtils;
import com.qidian.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(userService.login(dto));
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(userService.register(dto));
    }

    @GetMapping("/profile")
    public Result<UserVO> profile(@RequestHeader(AuthConstant.TOKEN_HEADER) String token) {
        String t = token.replace(AuthConstant.TOKEN_PREFIX, "");
        Long userId = JwtUtils.getUserId(t);
        return Result.ok(userService.getUserById(userId));
    }

    @GetMapping("/info/{id}")
    public Result<UserVO> info(@PathVariable Long id) {
        return Result.ok(userService.getUserById(id));
    }

    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestHeader(AuthConstant.TOKEN_HEADER) String token,
                                   @Valid @RequestBody RegisterDTO dto) {
        String t = token.replace(AuthConstant.TOKEN_PREFIX, "");
        Long userId = JwtUtils.getUserId(t);
        userService.updateProfile(userId, dto);
        return Result.ok();
    }

    @PostMapping("/balance/deduct")
    public Result<?> deductBalance(@RequestParam Long userId, @RequestParam Integer amount) {
        userService.deductBalance(userId, amount);
        return Result.ok();
    }

    @GetMapping("/list")
    public Result<PageResult<UserVO>> listUsers(
            @RequestHeader(AuthConstant.TOKEN_HEADER) String token,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(userService.listUsers(page, size));
    }
}
