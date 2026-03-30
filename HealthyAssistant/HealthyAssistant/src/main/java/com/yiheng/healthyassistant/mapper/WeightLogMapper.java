package com.yiheng.healthyassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yiheng.healthyassistant.entity.WeightLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 体重历史日志 Mapper
 *
 * @author 梁毅恒
 */
@Mapper
public interface WeightLogMapper extends BaseMapper<WeightLog> {
}
