package com.ince.springboottemplate.controller;

import com.ince.springboottemplate.common.BaseResponse;
import com.ince.springboottemplate.model.dto.RoomCreateRequest;
import com.ince.springboottemplate.model.dto.RoomJoinRequest;
import com.ince.springboottemplate.model.vo.RoomVO;
import com.ince.springboottemplate.services.RoomService;
import com.ince.springboottemplate.utils.ResultUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * @author inceChen
 * @description 房间管理控制器
 * @createDate 2025-01-15 10:00:00
 */
@RestController
@RequestMapping("/room")
@Tag(name = "房间管理", description = "房间相关的接口，包括创建房间、加入房间、获取房间信息等功能")
public class RoomController {

    @Resource
    private RoomService roomService;

    @PostMapping("/create")
    @Operation(summary = "创建房间", description = "创建一个新的打牌房间，系统会自动生成4位数字房间号")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "房间创建成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "500", description = "系统错误")
    })
    public BaseResponse<RoomVO> createRoom(
            @Parameter(description = "创建房间请求对象", required = true)
            @RequestBody @Valid RoomCreateRequest roomCreateRequest,
            HttpServletRequest request) {
        RoomVO roomVO = roomService.createRoom(roomCreateRequest, request);
        return ResultUtils.success(roomVO);
    }

    @PostMapping("/join")
    @Operation(summary = "加入房间", description = "通过房间号加入已存在的房间")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "加入房间成功"),
            @ApiResponse(responseCode = "400", description = "房间号格式错误或房间已满"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "404", description = "房间不存在或已关闭")
    })
    public BaseResponse<RoomVO> joinRoom(
            @Parameter(description = "加入房间请求对象", required = true)
            @RequestBody @Valid RoomJoinRequest roomJoinRequest,
            HttpServletRequest request) {
        RoomVO roomVO = roomService.joinRoom(roomJoinRequest, request);
        return ResultUtils.success(roomVO);
    }

    @GetMapping("/info/{roomCode}")
    @Operation(summary = "获取房间信息", description = "获取指定房间的详细信息，包括房间内的玩家列表和积分情况")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "获取成功"),
            @ApiResponse(responseCode = "400", description = "房间号格式错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "您不在此房间中"),
            @ApiResponse(responseCode = "404", description = "房间不存在")
    })
    public BaseResponse<RoomVO> getRoomInfo(
            @Parameter(description = "房间号", required = true, example = "1234")
            @PathVariable String roomCode,
            HttpServletRequest request) {
        RoomVO roomVO = roomService.getRoomInfo(roomCode, request);
        return ResultUtils.success(roomVO);
    }

    @PostMapping("/leave/{roomCode}")
    @Operation(summary = "离开房间", description = "离开指定的房间")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "离开房间成功"),
            @ApiResponse(responseCode = "400", description = "房间号格式错误"),
            @ApiResponse(responseCode = "401", description = "未登录")
    })
    public BaseResponse<Boolean> leaveRoom(
            @Parameter(description = "房间号", required = true, example = "1234")
            @PathVariable String roomCode,
            HttpServletRequest request) {
        Boolean result = roomService.leaveRoom(roomCode, request);
        return ResultUtils.success(result);
    }
}
