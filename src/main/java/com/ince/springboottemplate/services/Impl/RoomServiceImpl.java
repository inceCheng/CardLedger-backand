package com.ince.springboottemplate.services.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ince.springboottemplate.enums.ErrorCode;
import com.ince.springboottemplate.exception.BusinessException;
import com.ince.springboottemplate.mapper.RoomMapper;
import com.ince.springboottemplate.mapper.UserMapper;
import com.ince.springboottemplate.model.dto.RoomCreateRequest;
import com.ince.springboottemplate.model.dto.RoomJoinRequest;
import com.ince.springboottemplate.model.entity.Room;
import com.ince.springboottemplate.model.entity.User;
import com.ince.springboottemplate.model.vo.RoomPlayerVO;
import com.ince.springboottemplate.model.vo.RoomVO;
import com.ince.springboottemplate.services.RoomService;
import com.ince.springboottemplate.services.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author inceChen
 * @description 针对表【rooms(房间记录表)】的数据库操作Service实现
 * @createDate 2025-01-15 10:00:00
 */
@Service
@Slf4j
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements RoomService {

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
    public RoomVO createRoom(RoomCreateRequest roomCreateRequest, HttpServletRequest request) {
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        
        // 生成唯一房间号
        String roomCode = generateRoomCode();
        
        // 创建房间记录
        Room room = new Room();
        room.setRoomCode(roomCode);
        room.setRoomName(roomCreateRequest.getRoomName());
        room.setCreatorId(loginUser.getId());
        room.setStatus(1); // 活跃状态
        room.setMaxPlayers(roomCreateRequest.getMaxPlayers());
        room.setCreateTime(new Date());
        room.setUpdateTime(new Date());
        
        // 保存到数据库
        boolean saved = this.save(room);
        if (!saved) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "创建房间失败");
        }
        
        // 在Redis中初始化房间玩家列表，创建者自动加入
        String playersKey = ROOM_PLAYERS_KEY_PREFIX + roomCode;
        String scoresKey = ROOM_SCORES_KEY_PREFIX + roomCode;
        
        Set<String> players = new HashSet<>();
        players.add(loginUser.getId().toString());
        redisTemplate.opsForSet().add(playersKey, loginUser.getId().toString());
        redisTemplate.expire(playersKey, ROOM_EXPIRE_TIME, TimeUnit.SECONDS);
        
        // 初始化积分为0
        redisTemplate.opsForHash().put(scoresKey, loginUser.getId().toString(), "0.00");
        redisTemplate.expire(scoresKey, ROOM_EXPIRE_TIME, TimeUnit.SECONDS);
        
        // 返回房间信息
        return buildRoomVO(room, roomCode);
    }

    @Override
    public RoomVO joinRoom(RoomJoinRequest roomJoinRequest, HttpServletRequest request) {
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        String roomCode = roomJoinRequest.getRoomCode();
        
        // 检查房间是否存在
        QueryWrapper<Room> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_code", roomCode);
        queryWrapper.eq("status", 1); // 只能加入活跃状态的房间
        Room room = this.getOne(queryWrapper);
        
        if (room == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "房间不存在或已关闭");
        }
        
        String playersKey = ROOM_PLAYERS_KEY_PREFIX + roomCode;
        String scoresKey = ROOM_SCORES_KEY_PREFIX + roomCode;

        // 检查用户是否已在房间中
        Boolean isMember = redisTemplate.opsForSet().isMember(playersKey, loginUser.getId().toString());
        if (Boolean.TRUE.equals(isMember)) {
            // 用户已在房间中，直接返回房间信息
            return buildRoomVO(room, roomCode);
        }
        
        // 检查房间是否已满
        Set<Object> currentPlayers = redisTemplate.opsForSet().members(playersKey);
        if (currentPlayers != null && currentPlayers.size() >= room.getMaxPlayers()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "房间已满");
        }
        
        // 加入房间
        redisTemplate.opsForSet().add(playersKey, loginUser.getId().toString());
        redisTemplate.expire(playersKey, ROOM_EXPIRE_TIME, TimeUnit.SECONDS);
        
        // 初始化积分为0
        redisTemplate.opsForHash().put(scoresKey, loginUser.getId().toString(), "0.00");
        redisTemplate.expire(scoresKey, ROOM_EXPIRE_TIME, TimeUnit.SECONDS);
        
        return buildRoomVO(room, roomCode);
    }

    @Override
    public RoomVO getRoomInfo(String roomCode, HttpServletRequest request) {
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        
        // 检查房间是否存在
        QueryWrapper<Room> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_code", roomCode);
        Room room = this.getOne(queryWrapper);
        
        if (room == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "房间不存在");
        }
        
        // 检查用户是否在房间中
        String playersKey = ROOM_PLAYERS_KEY_PREFIX + roomCode;
        Boolean isMember = redisTemplate.opsForSet().isMember(playersKey, loginUser.getId().toString());
        if (!Boolean.TRUE.equals(isMember)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "您不在此房间中");
        }
        
        return buildRoomVO(room, roomCode);
    }

    @Override
    public Boolean leaveRoom(String roomCode, HttpServletRequest request) {
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        
        String playersKey = ROOM_PLAYERS_KEY_PREFIX + roomCode;
        String scoresKey = ROOM_SCORES_KEY_PREFIX + roomCode;
        
        // 从房间中移除用户
        Long removed = redisTemplate.opsForSet().remove(playersKey, loginUser.getId().toString());
        if (removed != null && removed > 0) {
            // 同时移除积分记录
            redisTemplate.opsForHash().delete(scoresKey, loginUser.getId().toString());
            return true;
        }
        
        return false;
    }

    @Override
    public String generateRoomCode() {
        Random random = new Random();
        String roomCode;
        int attempts = 0;
        int maxAttempts = 100; // 最多尝试100次
        
        do {
            // 生成4位数字房间号
            roomCode = String.format("%04d", random.nextInt(10000));
            attempts++;
            
            if (attempts > maxAttempts) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成房间号失败，请重试");
            }
        } while (isRoomCodeExists(roomCode));
        
        return roomCode;
    }

    /**
     * 检查房间号是否已存在
     */
    private boolean isRoomCodeExists(String roomCode) {
        QueryWrapper<Room> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_code", roomCode);
        queryWrapper.eq("status", 1); // 只检查活跃状态的房间
        return this.count(queryWrapper) > 0;
    }

    /**
     * 构建房间VO对象
     */
    private RoomVO buildRoomVO(Room room, String roomCode) {
        RoomVO roomVO = new RoomVO();
        BeanUtils.copyProperties(room, roomVO);
        
        // 获取创建者信息
        User creator = userMapper.selectById(room.getCreatorId());
        if (creator != null) {
            roomVO.setCreatorName(creator.getDisplayName());
        }
        
        // 获取房间内玩家信息
        String playersKey = ROOM_PLAYERS_KEY_PREFIX + roomCode;
        String scoresKey = ROOM_SCORES_KEY_PREFIX + roomCode;
        
        Set<Object> playerIds = redisTemplate.opsForSet().members(playersKey);
        if (playerIds != null && !playerIds.isEmpty()) {
            List<RoomPlayerVO> players = new ArrayList<>();
            
            for (Object playerIdObj : playerIds) {
                Long playerId = Long.valueOf(playerIdObj.toString());
                User player = userMapper.selectById(playerId);
                
                if (player != null) {
                    RoomPlayerVO playerVO = new RoomPlayerVO();
                    playerVO.setUserId(player.getId());
                    playerVO.setUsername(player.getUsername());
                    playerVO.setDisplayName(player.getDisplayName());
                    playerVO.setAvatar(player.getAvatar());
                    playerVO.setIsCreator(player.getId().equals(room.getCreatorId()));
                    
                    // 获取当前积分
                    Object scoreObj = redisTemplate.opsForHash().get(scoresKey, playerId.toString());
                    BigDecimal currentScore = scoreObj != null ? new BigDecimal(scoreObj.toString()) : BigDecimal.ZERO;
                    playerVO.setCurrentScore(currentScore);
                    
                    players.add(playerVO);
                }
            }
            
            // 按创建者优先，然后按加入时间排序
            players.sort((p1, p2) -> {
                if (p1.getIsCreator() && !p2.getIsCreator()) return -1;
                if (!p1.getIsCreator() && p2.getIsCreator()) return 1;
                return 0;
            });
            
            roomVO.setPlayers(players);
            roomVO.setCurrentPlayers(players.size());
        } else {
            roomVO.setPlayers(new ArrayList<>());
            roomVO.setCurrentPlayers(0);
        }
        
        return roomVO;
    }
}
