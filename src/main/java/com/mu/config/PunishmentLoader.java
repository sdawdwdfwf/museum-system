package com.mu.config;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.mu.mapper.UserPunishmentMapper;
import com.mu.pojo.entity.UserPunishment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static com.mu.pojo.entity.table.UserPunishmentTableDef.USER_PUNISHMENT;

@Slf4j
@Component
@RequiredArgsConstructor
public class PunishmentLoader implements CommandLineRunner {

    private final UserPunishmentMapper userPunishmentMapper;

    @Override
    public void run(String @NonNull ... args) {
        log.info("加载处罚信息...");
        List<UserPunishment> list = userPunishmentMapper.selectListWithRelationsByQuery(QueryWrapper.create()
                .where("status = ?", UserPunishment.ACTIVE)
                .and(USER_PUNISHMENT.END_TIME.isNull().or(USER_PUNISHMENT.END_TIME.gt(LocalDateTime.now()))));
        if(CollUtil.isEmpty(list)) {
            log.info("未查询到处罚信息");
            return;
        }
        for (UserPunishment p : list) {
            long duration;
            if (p.getEndTime() == null) {
                duration = -1;
            } else {
                duration = Duration.between(LocalDateTime.now(), p.getEndTime()).getSeconds();
            }
            StpUtil.disable(p.getUserId(), p.getPunishmentType().getTypeCode(), duration);
        }
        log.info("处罚信息加载完毕，size:{}", list.size());
    }
}
