package com.ince.springboottemplate.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ince.springboottemplate.model.dto.RoomCreateRequest;
import com.ince.springboottemplate.model.dto.RoomJoinRequest;
import com.ince.springboottemplate.model.entity.Room;
import com.ince.springboottemplate.model.vo.RoomVO;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author inceChen
 * @description 针对表【rooms(房间记录表)】的数据库操作Service
 * @createDate 2025-01-15 10:00:00
 */
public interface RoomService extends IService<Room> {

    /**
     * 创建房间
     * @param roomCreateRequest 创建房间请求
     * @param request HTTP请求
     * @return 创建的房间信息
     */
    RoomVO createRoom(RoomCreateRequest roomCreateRequest, HttpServletRequest request);

    /**
     * 加入房间
     * @param roomJoinRequest 加入房间请求
     * @param request HTTP请求
     * @return 房间信息
     */
    RoomVO joinRoom(RoomJoinRequest roomJoinRequest, HttpServletRequest request);

    /**
     * 获取房间信息
     * @param roomCode 房间号
     * @param request HTTP请求
     * @return 房间信息
     */
    RoomVO getRoomInfo(String roomCode, HttpServletRequest request);

    /**
     * 离开房间
     * @param roomCode 房间号
     * @param request HTTP请求
     * @return 是否成功
     */
    Boolean leaveRoom(String roomCode, HttpServletRequest request);

    /**
     * 生成唯一的4位房间号
     * @return 房间号
     */
    String generateRoomCode();
}
