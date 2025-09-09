package com.ince.springboottemplate.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ince.springboottemplate.model.dto.ScoreTransferRequest;
import com.ince.springboottemplate.model.entity.ScoreTransaction;
import com.ince.springboottemplate.model.vo.ScoreTransactionVO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * @author inceChen
 * @description 针对表【score_transactions(积分交易记录表)】的数据库操作Service
 * @createDate 2025-01-15 10:00:00
 */
public interface ScoreTransactionService extends IService<ScoreTransaction> {

    /**
     * 积分转账
     * @param scoreTransferRequest 积分转账请求
     * @param request HTTP请求
     * @return 交易记录
     */
    ScoreTransactionVO transferScore(ScoreTransferRequest scoreTransferRequest, HttpServletRequest request);

    /**
     * 获取房间的积分交易记录
     * @param roomCode 房间号
     * @param request HTTP请求
     * @return 交易记录列表
     */
    List<ScoreTransactionVO> getRoomTransactions(String roomCode, HttpServletRequest request);
}
