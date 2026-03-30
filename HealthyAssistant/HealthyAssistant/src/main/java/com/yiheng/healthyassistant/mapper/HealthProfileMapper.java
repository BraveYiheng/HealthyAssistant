package com.yiheng.healthyassistant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yiheng.healthyassistant.entity.HealthProfile;
import org.apache.ibatis.annotations.Mapper;

/**
 * HealthProfile 数据访问对象
 *
 * @author 梁毅恒
 */
@Mapper
public interface HealthProfileMapper extends BaseMapper<HealthProfile> {

}

