package com.qidian.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qidian.common.dto.*;
import com.qidian.common.entity.User;

import java.util.List;

public interface UserService extends IService<User> {
    UserVO login(LoginDTO dto);
    UserVO register(RegisterDTO dto);
    UserVO getUserById(Long id);
    void updateProfile(Long userId, RegisterDTO dto);
    void deductBalance(Long userId, Integer amount);
    PageResult<UserVO> listUsers(int page, int size);
}
