package com.ince.springboottemplate.controller;

import com.ince.springboottemplate.common.BaseResponse;
import com.ince.springboottemplate.model.dto.ScoreTransferRequest;
import com.ince.springboottemplate.model.vo.ScoreTransactionVO;
import com.ince.springboottemplate.services.ScoreTransactionService;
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

import java.util.List;

/**
 * @author inceChen
 * @description 积分管理控制器
 * @createDate 2025-01-15 10:00:00
 */
@RestController
@RequestMapping("/score")
@Tag(name = "积分管理", description = "积分相关的接口，包括积分转账、获取交易记录等功能")
public class ScoreController {

    @Resource
    private ScoreTransactionService scoreTransactionService;

    @PostMapping("/transfer")
    @Operation(summary = "积分转账", description = "在房间内给其他玩家转账积分")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "转账成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误或积分不足"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "您不在此房间中"),
            @ApiResponse(responseCode = "404", description = "接收用户不存在")
    })
    public BaseResponse<ScoreTransactionVO> transferScore(
            @Parameter(description = "积分转账请求对象", required = true)
            @RequestBody @Valid ScoreTransferRequest scoreTransferRequest,
            HttpServletRequest request) {
        ScoreTransactionVO transactionVO = scoreTransactionService.transferScore(scoreTransferRequest, request);
        return ResultUtils.success(transactionVO);
    }

    @GetMapping("/transactions/{roomCode}")
    @Operation(summary = "获取房间交易记录", description = "获取指定房间的所有积分交易记录")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "获取成功"),
            @ApiResponse(responseCode = "400", description = "房间号格式错误"),
            @ApiResponse(responseCode = "401", description = "未登录"),
            @ApiResponse(responseCode = "403", description = "您不在此房间中")
    })
    public BaseResponse<List<ScoreTransactionVO>> getRoomTransactions(
            @Parameter(description = "房间号", required = true, example = "1234")
            @PathVariable String roomCode,
            HttpServletRequest request) {
        List<ScoreTransactionVO> transactions = scoreTransactionService.getRoomTransactions(roomCode, request);
        return ResultUtils.success(transactions);
    }
}
