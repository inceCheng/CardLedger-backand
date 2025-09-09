package com.ince.springboottemplate.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 积分交易记录VO
 */
@Data
@Schema(description = "积分交易记录")
public class ScoreTransactionVO {
    
    @Schema(description = "交易ID")
    private Long id;

    @Schema(description = "房间号")
    private String roomCode;

    @Schema(description = "支出用户ID")
    private Long fromUserId;

    @Schema(description = "支出用户昵称")
    private String fromUserName;

    @Schema(description = "接收用户ID")
    private Long toUserId;

    @Schema(description = "接收用户昵称")
    private String toUserName;

    @Schema(description = "积分数量")
    private BigDecimal amount;

    @Schema(description = "交易时间")
    private Date transactionTime;

    @Schema(description = "格式化的交易时间")
    private String formattedTime;

    @Schema(description = "交易日志描述")
    private String logDescription;

    @Schema(description = "备注")
    private String remark;
}
