package com.ince.springboottemplate.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 房间记录表
 *
 * @TableName rooms
 */
@TableName(value = "rooms")
@Data
public class Room {
    /**
     * 房间ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 4位数字房间号
     */
    private String roomCode;

    /**
     * 房间名称
     */
    private String roomName;

    /**
     * 房间创建者ID
     */
    private Long creatorId;

    /**
     * 房间状态: 1=活跃, 0=已关闭
     */
    private Integer status;

    /**
     * 最大玩家数量
     */
    private Integer maxPlayers;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
