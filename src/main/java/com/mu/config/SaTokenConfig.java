package com.mu.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import com.mu.mapper.UserMapper;
import com.mu.pojo.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class SaTokenConfig implements WebMvcConfigurer {

    private final UserMapper userMapper;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            SaRouter.match("/**")
                    .notMatch("/users/login", "/users/register")
                    .check(r -> {
                        StpUtil.checkLogin();
                        long userId = StpUtil.getLoginIdAsLong();
                        User user = userMapper.selectOneById(userId);
                        if (user != null && User.DISABLE.equals(user.getStatus())) {
                            throw new RuntimeException("账号已被禁用");
                        }
                    });
        })).addPathPatterns("/**");
    }
}
