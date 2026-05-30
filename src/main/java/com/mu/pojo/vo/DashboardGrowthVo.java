package com.mu.pojo.vo;

import lombok.Data;

@Data
public class DashboardGrowthVo {

    /** 用户总数 */
    private long userCount;
    /** 文物总数 */
    private long relicCount;
    /** 内容总数 */
    private long contentCount;
}
