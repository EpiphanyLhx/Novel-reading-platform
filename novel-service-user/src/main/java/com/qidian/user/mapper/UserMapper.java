package com.qidian.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qidian.common.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
