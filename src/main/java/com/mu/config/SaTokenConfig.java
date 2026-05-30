package com.mu.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import com.mu.mapper.UserMapper;
import com.mu.pojo.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.LocalDate;
import java.util.Objects;

@Configuration
@RequiredArgsConstructor
public class SaTokenConfig implements WebMvcConfigurer {

    private final UserMapper userMapper;
    private final StringRedisTemplate redisTemplate;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                     @NonNull Object handler) {
                String date = LocalDate.now().toString();
                String system = request.getHeader("source");
                if (system == null) system = "web";
                redisTemplate.opsForHyperLogLog().add("visit:" + date + ":" + system, request.getRemoteAddr());
                return true;
            }
        }).addPathPatterns("/**");

        registry.addInterceptor(new SaInterceptor(handle -> SaRouter.match("/**")
                .notMatch("/users/login", "/users/register", "/common/**")
                .match("/common/files/upload")
                .check(r -> {
                    StpUtil.checkLogin();
                    long userId = StpUtil.getLoginIdAsLong();
                    User user = userMapper.selectOneById(userId);
                    if (user != null && Objects.equals(user.getStatus(), User.DISABLE)) {
                        throw new RuntimeException("账号已被禁用");
                    }
                }))).addPathPatterns("/**");
    }
}
