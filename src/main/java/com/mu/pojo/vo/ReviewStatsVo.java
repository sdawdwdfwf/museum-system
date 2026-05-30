package com.mu.pojo.vo;

import lombok.Data;

@Data
public class ReviewStatsVo {

    /** 审核总数 */
    private Long totalCount;
    /** 通过数 */
    private Long approvedCount;
    /** 拒绝数 */
    private Long rejectedCount;
    /** 通过率 */
    private String approvalRate;
    /** 拒绝率 */
    private String rejectionRate;
}
