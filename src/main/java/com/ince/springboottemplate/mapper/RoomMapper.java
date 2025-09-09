package com.ince.springboottemplate.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ince.springboottemplate.model.entity.Room;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author inceChen
 * @description 针对表【rooms(房间记录表)】的数据库操作Mapper
 * @createDate 2025-01-15 10:00:00
 */
@Mapper
public interface RoomMapper extends BaseMapper<Room> {

}
