package com.ince.springboottemplate.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 房间内玩家信息VO
 */
@Data
@Schema(description = "房间内玩家信息")
public class RoomPlayerVO {
    
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String displayName;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "当前积分")
    private BigDecimal currentScore;

    @Schema(description = "是否为房间创建者")
    private Boolean isCreator;
}
