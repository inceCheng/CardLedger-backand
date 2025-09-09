package com.ince.springboottemplate.controller;

import com.ince.springboottemplate.common.BaseResponse;
import com.ince.springboottemplate.utils.ResultUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器
 */
@RestController
@RequestMapping("/test")
@Tag(name = "测试接口", description = "用于测试系统各项功能")
@Slf4j
public class TestController {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/redis")
    @Operation(summary = "测试Redis连接", description = "测试Redis是否连接正常")
    public BaseResponse<String> testRedis() {
        try {
            // 测试基本的Redis操作
            String testKey = "test:connection";
            String testValue = "Redis connection is working!";
            
            // 写入数据
            redisTemplate.opsForValue().set(testKey, testValue);
            
            // 读取数据
            String result = (String) redisTemplate.opsForValue().get(testKey);
            
            // 删除测试数据
            redisTemplate.delete(testKey);
            
            log.info("Redis测试成功: {}", result);
            return ResultUtils.success("Redis连接正常: " + result);
            
        } catch (Exception e) {
            log.error("Redis测试失败", e);
            return ResultUtils.error(500, "Redis连接失败: " + e.getMessage());
        }
    }

    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查应用程序是否正常运行")
    public BaseResponse<String> health() {
        return ResultUtils.success("应用程序运行正常");
    }

    @GetMapping("/cors")
    @Operation(summary = "跨域测试", description = "测试跨域配置是否正常工作")
    public BaseResponse<String> corsTest() {
        return ResultUtils.success("跨域配置正常工作");
    }

}
