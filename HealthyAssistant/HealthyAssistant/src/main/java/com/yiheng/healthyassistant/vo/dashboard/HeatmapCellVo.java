package com.yiheng.healthyassistant.vo.dashboard;

import lombok.Data;

/**
 * 习惯打卡热力图格子（近90天）
 *
 * @author 梁毅恒
 */
@Data
public class HeatmapCellVo {
    /** 日期，格式 yyyy-MM-dd（前端 tooltip 显示） */
    private String date;
    /** 热力等级 0-4（0=无记录，4=最深绿） */
    private Integer level;
}
