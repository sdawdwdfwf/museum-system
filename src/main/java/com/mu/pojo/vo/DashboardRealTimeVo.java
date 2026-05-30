package com.mu.pojo.vo;

import lombok.Data;

@Data
public class DashboardRealTimeVo {

    /** 在线用户数 */
    private Long onlineCount;
    /** 今日新增用户 */
    private Long todayNewUsers;
    /** 今日内容提交量 */
    private Long todaySubmissions;
    /** 审核队列积压量 */
    private Long reviewBacklog;
    /** 总用户数 */
    private Long totalUsers;
    /** 总文物数 */
    private Long totalRelics;
}
