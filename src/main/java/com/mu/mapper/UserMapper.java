package com.mu.mapper;

import com.mybatisflex.core.BaseMapper;
import com.mu.pojo.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
