package com.yiheng.healthyassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yiheng.healthyassistant.entity.Habit;
import org.apache.ibatis.annotations.Mapper;

/**
 * Habit 数据访问对象
 *
 * @author 梁毅恒
 */
@Mapper
public interface HabitMapper extends BaseMapper<Habit> {

}

