package com.yiheng.healthyassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yiheng.healthyassistant.entity.HabitLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * HabitLog 数据访问对象
 *
 * @author 梁毅恒
 */
@Mapper
public interface HabitLogMapper extends BaseMapper<HabitLog> {

}

