package com.ince.springboottemplate.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 积分交易记录表
 *
 * @TableName score_transactions
 */
@TableName(value = "score_transactions")
@Data
public class ScoreTransaction {
    /**
     * 交易ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 房间号
     */
    private String roomCode;

    /**
     * 支出用户ID
     */
    private Long fromUserId;

    /**
     * 接收用户ID
     */
    private Long toUserId;

    /**
     * 积分数量
     */
    private BigDecimal amount;

    /**
     * 交易时间
     */
    private Date transactionTime;

    /**
     * 备注
     */
    private String remark;
}
