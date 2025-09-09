package com.ince.springboottemplate.services.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ince.springboottemplate.enums.ErrorCode;
import com.ince.springboottemplate.exception.BusinessException;
import com.ince.springboottemplate.mapper.ScoreTransactionMapper;
import com.ince.springboottemplate.mapper.UserMapper;
import com.ince.springboottemplate.model.dto.ScoreTransferRequest;
import com.ince.springboottemplate.model.entity.ScoreTransaction;
import com.ince.springboottemplate.model.entity.User;
import com.ince.springboottemplate.model.vo.ScoreTransactionVO;
import com.ince.springboottemplate.services.ScoreTransactionService;
import com.ince.springboottemplate.services.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author inceChen
 * @description 针对表【score_transactions(积分交易记录表)】的数据库操作Service实现
 * @createDate 2025-01-15 10:00:00
 */
@Service
@Slf4j
public class ScoreTransactionServiceImpl extends ServiceImpl<ScoreTransactionMapper, ScoreTransaction> 
        implements ScoreTransactionService {

    @Resource
    private UserService userService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String ROOM_PLAYERS_KEY_PREFIX = "room:players:";
    private static final String ROOM_SCORES_KEY_PREFIX = "room:scores:";
    private static final long ROOM_EXPIRE_TIME = 24 * 60 * 60; // 24小时，单位秒

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScoreTransactionVO transferScore(ScoreTransferRequest scoreTransferRequest, HttpServletRequest request) {
        // 获取当前登录用户
        User fromUser = userService.getLoginUser(request);
        String roomCode = scoreTransferRequest.getRoomCode();
        Long toUserId = scoreTransferRequest.getToUserId();
        BigDecimal amount = scoreTransferRequest.getAmount();

        // 检查转账用户不能是自己
        if (fromUser.getId().equals(toUserId)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "不能给自己转账");
        }

        // 检查接收用户是否存在
        User toUser = userMapper.selectById(toUserId);
        if (toUser == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "接收用户不存在");
        }

        String playersKey = ROOM_PLAYERS_KEY_PREFIX + roomCode;
        String scoresKey = ROOM_SCORES_KEY_PREFIX + roomCode;

        // 检查两个用户是否都在房间中
        Boolean fromUserInRoom = redisTemplate.opsForSet().isMember(playersKey, fromUser.getId().toString());
        Boolean toUserInRoom = redisTemplate.opsForSet().isMember(playersKey, toUserId.toString());

        if (!Boolean.TRUE.equals(fromUserInRoom)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "您不在此房间中");
        }
        if (!Boolean.TRUE.equals(toUserInRoom)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "接收用户不在此房间中");
        }

        // 更新Redis中的积分
        // 获取当前积分
        Object fromScoreObj = redisTemplate.opsForHash().get(scoresKey, fromUser.getId().toString());
        Object toScoreObj = redisTemplate.opsForHash().get(scoresKey, toUserId.toString());

        BigDecimal fromCurrentScore = fromScoreObj != null ? new BigDecimal(fromScoreObj.toString()) : BigDecimal.ZERO;
        BigDecimal toCurrentScore = toScoreObj != null ? new BigDecimal(toScoreObj.toString()) : BigDecimal.ZERO;

        // 计算新积分
        BigDecimal fromNewScore = fromCurrentScore.subtract(amount);
        BigDecimal toNewScore = toCurrentScore.add(amount);

        // 更新Redis中的积分
        redisTemplate.opsForHash().put(scoresKey, fromUser.getId().toString(), fromNewScore.toString());
        redisTemplate.opsForHash().put(scoresKey, toUserId.toString(), toNewScore.toString());
        // 延长过期时间
        redisTemplate.expire(scoresKey, ROOM_EXPIRE_TIME, TimeUnit.SECONDS);

        // 创建交易记录
        ScoreTransaction transaction = new ScoreTransaction();
        transaction.setRoomCode(roomCode);
        transaction.setFromUserId(fromUser.getId());
        transaction.setToUserId(toUserId);
        transaction.setAmount(amount);
        transaction.setTransactionTime(new Date());
        transaction.setRemark(scoreTransferRequest.getRemark());

        // 保存到数据库
        boolean saved = this.save(transaction);
        if (!saved) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "保存交易记录失败");
        }

        // 构建返回的VO对象
        return buildTransactionVO(transaction, fromUser, toUser);
    }

    @Override
    public List<ScoreTransactionVO> getRoomTransactions(String roomCode, HttpServletRequest request) {
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);

        // 检查用户是否在房间中
        String playersKey = ROOM_PLAYERS_KEY_PREFIX + roomCode;
        Boolean isMember = redisTemplate.opsForSet().isMember(playersKey, loginUser.getId().toString());
        if (!Boolean.TRUE.equals(isMember)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "您不在此房间中");
        }

        // 查询房间的交易记录
        QueryWrapper<ScoreTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_code", roomCode);
        queryWrapper.orderByDesc("transaction_time");
        
        List<ScoreTransaction> transactions = this.list(queryWrapper);

        // 转换为VO对象
        return transactions.stream().map(transaction -> {
            User fromUser = userMapper.selectById(transaction.getFromUserId());
            User toUser = userMapper.selectById(transaction.getToUserId());
            return buildTransactionVO(transaction, fromUser, toUser);
        }).collect(Collectors.toList());
    }

    /**
     * 构建交易记录VO对象
     */
    private ScoreTransactionVO buildTransactionVO(ScoreTransaction transaction, User fromUser, User toUser) {
        ScoreTransactionVO transactionVO = new ScoreTransactionVO();
        transactionVO.setId(transaction.getId());
        transactionVO.setRoomCode(transaction.getRoomCode());
        transactionVO.setFromUserId(transaction.getFromUserId());
        transactionVO.setFromUserName(fromUser != null ? fromUser.getDisplayName() : "未知用户");
        transactionVO.setToUserId(transaction.getToUserId());
        transactionVO.setToUserName(toUser != null ? toUser.getDisplayName() : "未知用户");
        transactionVO.setAmount(transaction.getAmount());
        transactionVO.setTransactionTime(transaction.getTransactionTime());
        transactionVO.setRemark(transaction.getRemark());

        // 格式化时间
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm");
        transactionVO.setFormattedTime(sdf.format(transaction.getTransactionTime()));

        // 生成交易日志描述
        String logDescription = String.format("时间：%s 用户%s给用户%s支出%s积分",
                sdf.format(transaction.getTransactionTime()),
                transactionVO.getFromUserName(),
                transactionVO.getToUserName(),
                transaction.getAmount());
        transactionVO.setLogDescription(logDescription);

        return transactionVO;
    }
}
