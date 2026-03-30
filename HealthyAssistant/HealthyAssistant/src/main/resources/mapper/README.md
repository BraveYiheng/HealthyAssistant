-- 该目录用于存放 MyBatis Mapper XML 映射文件
-- 示例：DietRecordMapper.xml, ExerciseRecordMapper.xml 等
-- 使用 MyBatis-Plus BaseMapper 时，无需编写简单的 CRUD XML
-- 仅在需要复杂的自定义 SQL 时使用此目录

-- 自定义 SQL 示例（可选）：
-- 
-- <mapper namespace="com.yiheng.healthyassistant.mapper.DietRecordMapper">
--   <select id="queryDailyCalories" resultType="java.math.BigDecimal">
--     SELECT SUM(calories) FROM diet_record 
--     WHERE user_id = #{userId} AND DATE(record_date) = #{date}
--   </select>
-- </mapper>

