package com.ince.springboottemplate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ince.springboottemplate.model.entity.ScoreTransaction;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author inceChen
 * @description 针对表【score_transactions(积分交易记录表)】的数据库操作Mapper
 * @createDate 2025-01-15 10:00:00
 */
@Mapper
public interface ScoreTransactionMapper extends BaseMapper<ScoreTransaction> {

}
