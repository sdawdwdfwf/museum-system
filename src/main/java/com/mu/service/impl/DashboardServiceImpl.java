package com.mu.service.impl;

import com.mu.pojo.entity.ContentReview;
import com.mu.pojo.entity.CulturalRelic;
import com.mu.pojo.entity.User;
import com.mybatisflex.core.query.QueryWrapper;
import com.mu.pojo.vo.DashboardGrowthVo;
import com.mu.pojo.vo.DashboardRealTimeVo;
import com.mu.service.ContentReviewService;
import com.mu.service.CulturalRelicService;
import com.mu.service.DashboardService;
import com.mu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.mu.pojo.entity.table.ContentReviewTableDef.CONTENT_REVIEW;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final StringRedisTemplate redisTemplate;
    private final UserService userService;
    private final ContentReviewService contentReviewService;
    private final CulturalRelicService culturalRelicService;

    @Override
    public DashboardRealTimeVo realTime() {
        DashboardRealTimeVo vo = new DashboardRealTimeVo();
        Long online = (long) redisTemplate.keys("sa-token:login:token:*").size();
        vo.setOnlineCount(online);

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().plusDays(1).atStartOfDay();
        vo.setTodayNewUsers(userService.count(QueryWrapper.create()
                        .between(User::getCreateTime, todayStart, todayEnd)));
        vo.setTodaySubmissions(contentReviewService.count(QueryWrapper.create()
                .between(User::getCreateTime, todayStart, todayEnd)));
        vo.setReviewBacklog(contentReviewService.count(QueryWrapper.create()
                .where(CONTENT_REVIEW.STATUS.eq(ContentReview.PENDING))));
        vo.setTotalUsers(userService.count());
        vo.setTotalRelics(culturalRelicService.count());
        return vo;
    }

    private static final List<String> SUBSYSTEMS = List.of("harmony", "system", "web");

    @Override
    public Map<String, Map<String, Long>> visits() {
        Map<String, Map<String, Long>> result = new LinkedHashMap<>();
        for (int i = 30; i >= 0; i--) {
            String date = LocalDate.now().minusDays(i).toString();
            Map<String, Long> subsystems = new LinkedHashMap<>();
            for (String sys : SUBSYSTEMS) {
                Long count = redisTemplate.opsForHyperLogLog().size("visit:" + date + ":" + sys);
                subsystems.put(sys, count != null ? count : 0L);
            }
            result.put(date, subsystems);
        }
        return result;
    }

    @Override
    public Map<String, DashboardGrowthVo> growth(LocalDate startDate) {
        LocalDateTime start = startDate.atStartOfDay();
        Map<String, DashboardGrowthVo> map = new LinkedHashMap<>();

        userService.list(QueryWrapper.create().between(User::getCreateTime, start, LocalDateTime.now()).orderBy(User::getCreateTime, true))
                .forEach(u -> map.computeIfAbsent(
                        u.getCreateTime().toLocalDate().toString(),
                        k -> new DashboardGrowthVo()).setUserCount(
                        map.get(u.getCreateTime().toLocalDate().toString()).getUserCount() + 1));

        culturalRelicService.list(QueryWrapper.create().between(CulturalRelic::getCreateTime, start, LocalDateTime.now()).orderBy(User::getCreateTime, true))
                .forEach(r -> map.computeIfAbsent(
                        r.getCreateTime().toLocalDate().toString(),
                        k -> new DashboardGrowthVo()).setRelicCount(
                        map.get(r.getCreateTime().toLocalDate().toString()).getRelicCount() + 1));

        contentReviewService.list(QueryWrapper.create().between(ContentReview::getCreateTime, start, LocalDateTime.now()).orderBy(User::getCreateTime, true))
                .forEach(r -> map.computeIfAbsent(
                        r.getCreateTime().toLocalDate().toString(),
                        k -> new DashboardGrowthVo()).setContentCount(
                        map.get(r.getCreateTime().toLocalDate().toString()).getContentCount() + 1));

        return map;
    }
}
