package com.ince.springboottemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 积分转账请求
 */
@Data
@Schema(description = "积分转账请求")
public class ScoreTransferRequest {
    
    @Schema(description = "房间号", example = "1234")
    @NotBlank(message = "房间号不能为空")
    @Pattern(regexp = "^\\d{4}$", message = "房间号必须是4位数字")
    private String roomCode;

    @Schema(description = "接收用户ID", example = "123456789")
    @NotNull(message = "接收用户ID不能为空")
    private Long toUserId;

    @Schema(description = "积分数量", example = "5.5")
    @NotNull(message = "积分数量不能为空")
    @DecimalMin(value = "0.01", message = "积分数量必须大于0")
    @DecimalMax(value = "999999.99", message = "积分数量不能超过999999.99")
    @Digits(integer = 6, fraction = 2, message = "积分数量最多6位整数，2位小数")
    private BigDecimal amount;

    @Schema(description = "备注", example = "赢牌奖励")
    @Size(max = 255, message = "备注不能超过255个字符")
    private String remark;
}
