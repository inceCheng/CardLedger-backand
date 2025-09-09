package com.ince.springboottemplate.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 加入房间请求
 */
@Data
@Schema(description = "加入房间请求")
public class RoomJoinRequest {
    
    @Schema(description = "房间号", example = "1234")
    @NotBlank(message = "房间号不能为空")
    @Pattern(regexp = "^\\d{4}$", message = "房间号必须是4位数字")
    private String roomCode;
}
