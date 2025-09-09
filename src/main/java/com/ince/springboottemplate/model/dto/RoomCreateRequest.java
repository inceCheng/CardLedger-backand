package com.ince.springboottemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建房间请求
 */
@Data
@Schema(description = "创建房间请求")
public class RoomCreateRequest {
    
    @Schema(description = "房间名称", example = "友谊赛")
    @Size(max = 100, message = "房间名称不能超过100个字符")
    private String roomName;

    @Schema(description = "最大玩家数量", example = "10")
    @Min(value = 2, message = "最少需要2个玩家")
    @Max(value = 10, message = "最多支持10个玩家")
    private Integer maxPlayers = 10;
}
