package com.qidian.user.service.impl;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qidian.common.dto.*;
import com.qidian.common.entity.User;
import com.qidian.common.exception.BizException;
import com.qidian.common.utils.JwtUtils;
import com.qidian.user.mapper.UserMapper;
import com.qidian.user.service.UserService;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /**
     * 启动时自动检查并创建管理员账号
     */
    @PostConstruct
    public void initAdminUser() {
        try {
            Long count = this.count(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "admin"));
            if (count == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(SecureUtil.md5("admin"));
                admin.setNickname("系统管理员");
                admin.setEmail("admin@qidian.com");
                admin.setStatus(1);
                admin.setBalance(999999);
                this.save(admin);
                System.out.println("[Admin] 管理员账号已自动创建: admin / admin");
            }
        } catch (Exception e) {
            System.err.println("[Admin] 管理员账号创建失败: " + e.getMessage());
        }
    }

    @Override
    public UserVO login(LoginDTO dto) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null) {
            throw new BizException(401, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被禁用");
        }
        String encryptedPwd = SecureUtil.md5(dto.getPassword());
        if (!encryptedPwd.equals(user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        return buildVO(user);
    }

    @Override
    public UserVO register(RegisterDTO dto) {
        long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BizException(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(SecureUtil.md5(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setStatus(1);
        user.setBalance(100);
        this.save(user);
        return buildVO(user);
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = this.getById(id);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setBalance(user.getBalance());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    @Override
    public void updateProfile(Long userId, RegisterDTO dto) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(SecureUtil.md5(dto.getPassword()));
        }
        this.updateById(user);
    }

    @Override
    public void deductBalance(Long userId, Integer amount) {
        User user = this.getById(userId);
        if (user == null) throw new BizException(404, "用户不存在");
        int balance = user.getBalance() != null ? user.getBalance() : 0;
        if (balance < amount) throw new BizException(400, "书币余额不足");
        user.setBalance(balance - amount);
        this.updateById(user);
    }

    @Override
    public PageResult<UserVO> listUsers(int page, int size) {
        Page<User> userPage = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreateTime);
        this.page(userPage, wrapper);
        List<UserVO> vos = userPage.getRecords().stream().map(user -> {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setEmail(user.getEmail());
            vo.setAvatar(user.getAvatar());
            vo.setBalance(user.getBalance());
            vo.setCreateTime(user.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
        return PageResult.of(userPage.getTotal(), userPage.getCurrent(),
                userPage.getSize(), vos);
    }

    private UserVO buildVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setBalance(user.getBalance());
        vo.setToken(JwtUtils.createToken(user.getId(), user.getUsername()));
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
