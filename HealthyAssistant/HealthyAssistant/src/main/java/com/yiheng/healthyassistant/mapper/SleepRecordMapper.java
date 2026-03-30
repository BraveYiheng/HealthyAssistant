package com.yiheng.healthyassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yiheng.healthyassistant.entity.SleepRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * SleepRecord 数据访问对象
 *
 * @author 梁毅恒
 */
@Mapper
public interface SleepRecordMapper extends BaseMapper<SleepRecord> {

}

