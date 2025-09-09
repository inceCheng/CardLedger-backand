package com.ince.springboottemplate.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 房间信息VO
 */
@Data
@Schema(description = "房间信息")
public class RoomVO {
    
    @Schema(description = "房间ID")
    private Long id;

    @Schema(description = "房间号")
    private String roomCode;

    @Schema(description = "房间名称")
    private String roomName;

    @Schema(description = "创建者ID")
    private Long creatorId;

    @Schema(description = "创建者昵称")
    private String creatorName;

    @Schema(description = "房间状态: 1=活跃, 0=已关闭")
    private Integer status;

    @Schema(description = "最大玩家数量")
    private Integer maxPlayers;

    @Schema(description = "当前玩家数量")
    private Integer currentPlayers;

    @Schema(description = "房间内的玩家列表")
    private List<RoomPlayerVO> players;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;
}
