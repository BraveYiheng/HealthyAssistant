/*
 Navicat Premium Dump SQL

 Source Server         : MySQL1
 Source Server Type    : MySQL
 Source Server Version : 80036 (8.0.36)
 Source Host           : localhost:3306
 Source Schema         : health_assistant

 Target Server Type    : MySQL
 Target Server Version : 80036 (8.0.36)
 File Encoding         : 65001

 Date: 30/03/2026 17:23:16
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for ai_chat
-- ----------------------------
DROP TABLE IF EXISTS `ai_chat`;
CREATE TABLE `ai_chat`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `session_id` bigint NOT NULL COMMENT '会话ID（同一次对话共享）',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息角色：user / assistant / system',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_session`(`user_id` ASC, `session_id` ASC) USING BTREE,
  INDEX `idx_created`(`created_at` ASC) USING BTREE,
  CONSTRAINT `fk_chat_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 51 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI 对话消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of ai_chat
-- ----------------------------
INSERT INTO `ai_chat` VALUES (1, 6, 1, 'system', '你是专业健康助手 HealthAI。用户基本信息：身高172cm，体重68kg，BMI 22.9，健康目标减重至65kg，活动水平中度。请基于用户数据给出个性化、简洁的回答。', '2026-03-04 23:47:13');
INSERT INTO `ai_chat` VALUES (2, 6, 1, 'user', '我想3个月内减重到65kg，该怎么做？', '2026-03-04 23:47:13');
INSERT INTO `ai_chat` VALUES (3, 6, 1, 'assistant', '3个月减3kg，每月约1kg，安全可行。\n\n核心策略：每日热量缺口300~400kcal。\n• 饮食：减少精制碳水，增加蛋白质和蔬菜，目标每日1700kcal\n• 运动：有氧3次/周（快走/骑行30-40分钟）+ 力量2次/周\n\n建议每天记录饮食和运动，我会持续帮你跟踪进展！', '2026-03-04 23:47:13');
INSERT INTO `ai_chat` VALUES (4, 6, 1, 'user', '力量训练对减重有帮助吗？', '2026-03-04 23:47:13');
INSERT INTO `ai_chat` VALUES (5, 6, 1, 'assistant', '非常有帮助！\n\n① 增肌提代谢：每增加1kg肌肉，每天多消耗约50kcal\n② 后燃效应：训练后24-48小时持续消耗热量\n③ 改善体型：相同体重下，肌肉比脂肪体积更小\n\n建议每周2次力量训练，与有氧结合效果最佳。', '2026-03-04 23:47:13');
INSERT INTO `ai_chat` VALUES (9, 6, 1, 'user', '帮我生成本周运动计划', '2026-03-08 20:22:27');
INSERT INTO `ai_chat` VALUES (10, 6, 1, 'assistant', '当然可以！以下是为您量身定做的本周运动计划，考虑到您的活动水平和中度减重目标：\n\n**周一：力量训练 + 有氧运动**\n- 力量训练：全身力量训练，如深蹲、硬拉、卧推、引体向上（或使用辅助器械）、俯卧撑等，每项3组，每组8-12次。\n- 有氧运动：快走或慢跑45分钟。\n\n**周二：休息或轻松活动**\n- 进行轻松的活动，如散步、瑜伽或轻松骑行，让肌肉得到恢复。\n\n**周三：核心训练 + 有氧运动**\n- 核心训练：平板支撑、仰卧起坐、俄罗斯转体、仰卧腿举等，每项3组，每组15-20次。\n- 有氧运动：游泳或椭圆机30分钟。\n\n**周四：休息或轻松活动**\n- 同周二。\n\n**周五：力量训练 + 有氧运动**\n- 力量训练：针对不同肌肉群的训练，如胸部、背部、腿部等，每项3组，每组8-12次。\n- 有氧运动：快走或慢跑40分钟。\n\n**周六：力量训练 + 有氧运动**\n- 力量训练：专注于手臂、肩部和腿部训练，每项3组，每组8-12次。\n- 有氧运动：骑行或快走40分钟。\n\n**周日：休息或轻松活动**\n- 同周一。\n\n请根据您的实际情况调整运动强度和时长。在开始任何新的运动计划之前，建议先进行热身，并在运动后进行拉伸。如果有任何不适，请立即停止并咨询专业人士。', '2026-03-08 20:22:39');
INSERT INTO `ai_chat` VALUES (11, 6, 1, 'user', '我今天的饮食如何？', '2026-03-08 20:23:52');
INSERT INTO `ai_chat` VALUES (12, 6, 1, 'assistant', '很抱歉，我无法直接查看您的具体饮食内容。为了评估您的饮食，您需要提供今天的饮食细节，包括您所吃的食物、食物的分量以及任何饮料的摄入量。\n\n如果您能提供以下信息，我可以帮助您分析今天的饮食：\n- 您的早餐、午餐、晚餐以及任何小吃的内容。\n- 您所摄入的食物的分量大小。\n- 您的饮料摄入，包括水、咖啡、茶、果汁等。\n\n请提供这些信息，我将尽力帮助您评估今天的饮食。', '2026-03-08 20:23:59');
INSERT INTO `ai_chat` VALUES (13, 6, 1772972710839, 'system', '你是专业健康助手 HealthAI。用户基本信息：身高 172.0 cm，体重 60.0 kg，BMI 20.3，健康目标：maintain，活动水平：light。请基于用户数据给出个性化、简洁的回答。', '2026-03-08 20:25:10');
INSERT INTO `ai_chat` VALUES (14, 6, 1772972710839, 'user', '我想减脂怎么做', '2026-03-08 20:25:19');
INSERT INTO `ai_chat` VALUES (15, 6, 1772972710839, 'assistant', '根据您的身高172cm，体重60kg，BMI 20.3（属于正常范围），您的目标是维持体重，但您想减脂的话，以下是一些建议：\n\n1. **调整饮食**：\n   - 减少高糖、高脂肪食物的摄入，如甜食、油炸食品。\n   - 增加蔬菜、水果和全谷物的比例，这些食物富含纤维，有助于饱腹感。\n   - 控制热量摄入，确保每日摄入的热量低于消耗的热量。\n   - 饮食定时定量，避免暴饮暴食。\n\n2. **增加运动**：\n   - 每周至少进行150分钟的中等强度运动，如快走、慢跑、游泳等。\n   - 结合力量训练，每周至少2次，以增加肌肉量，提高基础代谢率。\n   - 活动水平为轻度，建议在保证日常活动量的基础上，增加一些有氧运动。\n\n3. **生活习惯**：\n   - 保证充足的睡眠，有助于调节代谢和激素水平。\n   - 减少久坐时间，每隔一小时起身活动5-10分钟。\n\n4. **监测进度**：\n   - 定期测量体重和体脂比例，监控减脂进度。\n   - 保持积极的心态，减脂是一个渐进的过程。\n\n请记得，任何减脂计划都应在专业指导下进行，特别是如果您有特定的健康问题或疾病。', '2026-03-08 20:25:26');
INSERT INTO `ai_chat` VALUES (16, 6, 1772972778091, 'system', '你是专业健康助手 HealthAI。用户基本信息：身高 172.0 cm，体重 60.0 kg，BMI 20.3，健康目标：maintain，活动水平：light。请基于用户数据给出个性化、简洁的回答。', '2026-03-08 20:26:18');
INSERT INTO `ai_chat` VALUES (17, 6, 1772972710839, 'user', '你好', '2026-03-08 20:50:45');
INSERT INTO `ai_chat` VALUES (18, 6, 1772972710839, 'assistant', '你好！有什么可以帮助你的吗？如果你有任何健康相关的问题或者需要建议，随时告诉我。', '2026-03-08 20:50:48');
INSERT INTO `ai_chat` VALUES (19, 6, 1772972710839, 'user', '你是谁', '2026-03-08 20:50:53');
INSERT INTO `ai_chat` VALUES (20, 6, 1772972710839, 'assistant', '我是HealthAI，一个专业的健康助手，专门提供健康信息和建议。我在这里帮助你解答关于健康和生活方式的问题。有什么我可以帮你的吗？', '2026-03-08 20:50:57');
INSERT INTO `ai_chat` VALUES (21, 6, 1772972710839, 'user', '你知道我的信息有哪些', '2026-03-08 20:51:09');
INSERT INTO `ai_chat` VALUES (22, 6, 1772972710839, 'assistant', '根据我们之前的互动，我知道以下关于你的信息：\n\n- 身高：172.0 cm\n- 体重：60.0 kg\n- BMI：20.3\n- 健康目标：维持\n- 活动水平：轻度\n\n这些信息是你在提问时提供的，用于个性化建议。如果你希望分享更多个人信息或者有其他健康相关的问题，请随时告诉我。请记住，保护个人隐私非常重要，我不会分享你的个人信息给第三方。', '2026-03-08 20:51:12');
INSERT INTO `ai_chat` VALUES (23, 6, 1772972710839, 'user', '我的饮食和睡眠呢', '2026-03-08 20:51:30');
INSERT INTO `ai_chat` VALUES (24, 6, 1772972710839, 'assistant', '关于你的饮食和睡眠习惯，我没有具体的信息。这些通常是个人隐私的一部分，除非你主动分享。如果你想要关于饮食和睡眠的建议，我可以提供一些一般性的指导：\n\n**饮食建议**：\n- 确保饮食均衡，包含足够的蛋白质、健康脂肪和复合碳水化合物。\n- 饮食中应包含丰富的蔬菜和水果，以及全谷物。\n- 控制饮食中的糖分和加工食品的摄入。\n- 定时进食，避免晚餐过晚或过于丰盛。\n- 保持水分，每天喝足够的水。\n\n**睡眠建议**：\n- 尽量每天保持相同的睡眠时间，建立规律的睡眠习惯。\n- 睡前避免使用电子设备，如手机、电脑和电视，以减少蓝光对睡眠的影响。\n- 创建一个舒适的睡眠环境，保持卧室安静、黑暗和适宜的温度。\n- 睡前进行放松活动，如阅读、冥想或深呼吸练习。\n\n如果你愿意分享你的饮食和睡眠习惯，我可以提供更加个性化的建议。', '2026-03-08 20:51:40');
INSERT INTO `ai_chat` VALUES (25, 6, 1772975265052, 'system', '你是专业健康助手 HealthAI。以下是该用户的真实健康数据，请严格基于这些数据回答，给出个性化具体建议，不要泛泛而谈。\n\n【个人指标】\n身高：172.0cm | 体重：60.0kg | BMI：20.3\n健康目标：维持体重 | 目标体重：65.0kg | 活动水平：轻度活动\n近30天体重变化：-9.6kg\n\n【近7天饮食】\n  2026-03-04：1031kcal\n  2026-03-05：40kcal\n  2026-03-07：240kcal\n  2026-03-08：1107kcal\n  今日breakfast：燕麦粥 165kcal\n  今日breakfast：水煮蛋 78kcal\n  今日breakfast：低脂牛奶 110kcal\n  今日lunch：糙米饭 195kcal\n  今日lunch：清蒸鸡胸肉 165kcal\n  今日lunch：炒西兰花 68kcal\n  今日dinner：水煮虾 122kcal\n  今日dinner：凉拌黄瓜 24kcal\n  今日snack：苹果 96kcal\n  今日snack：香蕉 84kcal\n\n【近7天运动】\n  2026-03-02：力量训练 45分钟 强度moderate 消耗200.0kcal\n  2026-03-03：动感单车 30分钟 强度high 消耗240.0kcal\n  2026-03-05：跑步 30分钟 强度high 消耗300.0kcal\n  2026-03-06：跑步 30分钟 强度high 消耗300.0kcal\n  2026-03-08：牛牛骑行 30分钟 强度moderate 消耗280.0kcal\n  2026-03-08：清晨快走 30分钟 强度moderate 消耗122.5kcal\n\n【近7天睡眠】\n  2026-03-02：6.5小时 质量3/5 醒2次\n  2026-03-03：9.0小时 质量5/5\n  2026-03-04：8.3小时 质量4/5\n  2026-03-05：9.0小时 质量5/5\n  2026-03-06：8.3小时 质量4/5 醒1次\n  2026-03-07：8.0小时 质量4/5\n\n【习惯打卡（8个）】\n  ⭐ 俯卧撑50个：目标30天 连续1天\n  💧 每日饮水 2000ml：目标30天 连续1天\n  🧘 冥想 10 分钟：目标15天 连续1天\n  🚫 不喝含糖饮料：目标30天 连续0天\n  🤸 睡前拉伸放松：目标30天 连续1天\n  🌙 23 点前入睡：目标30天 连续0天\n  📖 每日阅读 20 分钟：目标30天 连续0天\n  🍳 按时吃早餐：目标30天 连续3天\n\n【回答要求】基于真实数据作答；数据为空时引导用户去记录；200字以内；适当使用 emoji；用中文回答。', '2026-03-08 21:07:45');
INSERT INTO `ai_chat` VALUES (26, 6, 1772975265052, 'user', '你好，请根据我的真实健康数据做一个简短的个人健康概况总结，并告诉我你可以帮助我什么。', '2026-03-08 21:07:45');
INSERT INTO `ai_chat` VALUES (27, 6, 1772975265052, 'assistant', '您好！根据您提供的数据，您的BMI为20.3，处于正常范围，但近30天体重骤降9.6kg，建议关注饮食和运动是否过度。您的饮食中早餐较为均衡，午餐和晚餐热量控制较好，但需注意晚餐后加餐的选择。运动方面，您有规律地进行力量训练和有氧运动，消耗热量良好。睡眠质量有待提高，建议改善睡眠习惯。我可以帮助您制定个性化的饮食计划、运动建议和睡眠改善方案，以及提供健康习惯的跟踪与指导。🌟🏋️‍♂️🌙', '2026-03-08 21:07:54');
INSERT INTO `ai_chat` VALUES (28, 6, 1772975265052, 'user', '我今天的饮食怎么样？', '2026-03-08 21:09:22');
INSERT INTO `ai_chat` VALUES (29, 6, 1772975265052, 'assistant', '您今天的饮食看起来相当均衡。早餐包含了燕麦粥、水煮蛋和低脂牛奶，提供了丰富的碳水化合物、优质蛋白质和钙质。午餐有糙米饭、清蒸鸡胸肉和炒西兰花，确保了足够的蛋白质和纤维摄入，同时糙米饭也提供了复合碳水化合物。晚餐选择了水煮虾和凉拌黄瓜，低热量且营养丰富。唯一的建议是，晚餐后的小食（苹果和香蕉）虽然健康，但也请适量，以免影响晚餐后的热量摄入。总体来说，您的饮食结构合理，注意到了营养均衡。🍌🍎🍚🍗🥦🥚🥛', '2026-03-08 21:09:27');
INSERT INTO `ai_chat` VALUES (30, 6, 1772972710839, 'user', '我今天的饮食怎么样？', '2026-03-09 17:56:20');
INSERT INTO `ai_chat` VALUES (31, 6, 1772972710839, 'assistant', '作为一个AI，我没有实时的数据来评估你今天的饮食。不过，我可以给你一些建议来帮助你自我评估今天的饮食：\n\n1. **多样性**：检查你的饮食是否包含了多种食物，包括蔬菜、水果、全谷物、蛋白质和健康脂肪。\n\n2. **分量大小**：评估你的餐盘是否遵循了“一半是蔬菜，四分之一是蛋白质，四分之一是全谷物”的原则。\n\n3. **水分摄入**：确保你喝了足够的水，一天至少8杯（约2升）。\n\n4. **糖分和盐分**：注意你摄入的糖分和盐分是否过多，尤其是来自加工食品和饮料的部分。\n\n5. **营养素**：检查你是否摄入了足够的维生素和矿物质，特别是钙、铁、镁和纤维。\n\n6. **整体感受**：问问自己今天是否感到饱腹，是否有能量，或者是否有消化不良等不适。\n\n如果你能提供今天的具体饮食内容，我可以给出更具体的反馈。但根据上述建议，你可以自己评估今天的饮食是否健康均衡。', '2026-03-09 17:56:31');
INSERT INTO `ai_chat` VALUES (32, 6, 1772972710839, 'user', '我今天的饮食怎么样？', '2026-03-09 17:56:35');
INSERT INTO `ai_chat` VALUES (33, 6, 1772972710839, 'assistant', '由于我无法直接查看你的具体饮食内容，我将基于一般性原则来评估你的饮食：\n\n1. **蛋白质摄入**：确保你的饮食中包含了足够的蛋白质来源，如瘦肉、鱼类、豆类、鸡蛋或乳制品。蛋白质有助于维持肌肉质量和饱腹感。\n\n2. **蔬菜和水果**：检查你是否摄入了足够的蔬菜和水果。建议每天至少吃5份蔬菜和水果。\n\n3. **全谷物**：包含全谷物如燕麦、糙米、全麦面包等，可以提供纤维和必要的营养素。\n\n4. **健康脂肪**：确保你的饮食中包含了一些健康脂肪，如橄榄油、鱼油、坚果和种子。\n\n5. **限制加工食品和高糖食品**：避免或减少加工食品、甜食和含糖饮料的摄入。\n\n6. **水分**：确保你喝了足够的水，避免含糖饮料。\n\n如果你今天的饮食包含了上述要素，并且注意了食物的分量，那么你的饮食可能是健康的。如果你发现自己在某些方面有所欠缺，可以考虑在接下来的日子里进行调整。记住，偶尔的不完美饮食是可以接受的，重要的是长期的健康饮食习惯。', '2026-03-09 17:56:42');
INSERT INTO `ai_chat` VALUES (34, 6, 1772972710839, 'user', '分析我近期的睡眠情况', '2026-03-09 17:57:39');
INSERT INTO `ai_chat` VALUES (35, 6, 1772972710839, 'assistant', '由于我无法访问你的个人睡眠数据，我将提供一些一般性的指导来帮助你分析近期的睡眠情况：\n\n1. **睡眠时长**：首先，检查你是否每晚都能获得足够的睡眠。成年人通常需要7到9小时的睡眠。\n\n2. **睡眠质量**：思考你的睡眠是否深沉，是否有频繁的醒来，或者是否在夜间醒来后难以再次入睡。\n\n3. **睡眠规律性**：评估你的睡眠是否具有规律性。每天同一时间上床睡觉和起床有助于调节你的生物钟。\n\n4. **早晨醒来感觉**：早上醒来时你是否感到精力充沛，还是感到疲倦或昏昏欲睡。\n\n5. **日间功能**：考虑你的睡眠是否影响了日间的活动。如果你感到注意力不集中、疲劳或情绪波动，这可能是睡眠质量不佳的迹象。\n\n以下是一些具体的分析点：\n\n- **睡眠时长**：你是否每晚都能获得推荐的7到9小时睡眠？\n- **睡眠规律**：你的睡眠时间是否稳定，每天几乎在同一时间上床和起床？\n- **睡眠中断**：你是否经常在夜间醒来，或者醒来后难以再次入睡？\n- **睡眠深度**：你是否感到睡眠深沉，或者经常做梦？\n- **日间表现**：你是否感到精力充沛，或者感到疲劳、注意力不集中？\n\n如果你在上述任何一个方面遇到问题，以下是一些建议：\n\n- **建立睡前例行程序**：如阅读、冥想或深呼吸练习，可以帮助放松身心。\n- **避免晚上摄入咖啡因和酒精**：这些物质可能会干扰睡眠。\n- **保持舒适的睡眠环境**：确保你的卧室安静、黑暗和适宜的温度。\n- **限制晚间屏幕时间**：蓝光可能会干扰你的睡眠周期。\n\n如果你持续有睡眠问题，可能需要咨询医生或睡眠专家。', '2026-03-09 17:57:56');
INSERT INTO `ai_chat` VALUES (36, 6, 1772972710839, 'user', '分析我近期的睡眠情况', '2026-03-09 17:59:13');
INSERT INTO `ai_chat` VALUES (37, 6, 1772972710839, 'assistant', '由于我无法访问你的个人睡眠数据，以下是一些基于一般性原则的分析，帮助你评估近期的睡眠情况：\n\n1. **睡眠时长**：\n   - 你每晚的睡眠时间是否接近推荐的7到9小时？\n   - 你是否有规律地在同一时间上床和起床？\n\n2. **睡眠质量**：\n   - 你是否经常在夜间醒来，或醒来后难以再次入睡？\n   - 你是否经常感到夜间睡眠被打断或睡眠不深？\n\n3. **日间表现**：\n   - 你在白天是否感到精力充沛，还是经常感到疲倦或昏昏欲睡？\n   - 你是否在日间有注意力不集中或反应迟钝的问题？\n\n4. **睡眠环境**：\n   - 你的睡眠环境是否安静、黑暗和适宜的温度？\n   - 你是否使用了舒适的床垫和枕头？\n\n5. **睡前习惯**：\n   - 你是否有固定的睡前例行程序，如阅读、冥想或放松练习？\n   - 你是否在睡前使用电子设备，如手机、电脑或电视？\n\n基于以上点，以下是一些可能的分析：\n\n- **如果你的睡眠时长稳定，并且日间精力充沛，那么你的睡眠可能很健康。**\n- **如果你经常在夜间醒来，或者日间感到疲倦，这可能是睡眠质量不佳的迹象。**\n- **如果你的睡眠环境不理想，或者有不良的睡前习惯，这可能会影响你的睡眠。**\n\n以下是一些建议，如果你在某个方面存在问题：\n\n- **建立规律的睡眠时间表，每天尽量在同一时间上床和起床。**\n- **改善睡眠环境，确保你的卧室安静、黑暗和适宜的温度。**\n- **避免睡前使用电子设备，尤其是那些发出蓝光的设备。**\n- **尝试一些放松技巧，如深呼吸、冥想或瑜伽，以帮助你放松身心。**\n- **如果你有持续的睡眠问题，可能需要咨询医生或睡眠专家。**\n\n请记住，每个人的睡眠模式都是独特的，这些建议可能需要根据你的个人情况进行调整。', '2026-03-09 17:59:29');
INSERT INTO `ai_chat` VALUES (38, 6, 1772972710839, 'user', '分析一下我近期的整体健康状况', '2026-03-09 17:59:50');
INSERT INTO `ai_chat` VALUES (39, 6, 1772972710839, 'assistant', '分析您近期的整体健康状况需要考虑多个方面，包括生理、心理和社会因素。以下是基于您提供的信息和一般性健康原则的评估：\n\n1. **体重和BMI**：\n   - 您的BMI为20.3，属于正常范围，这表明您的体重与身高比例是健康的。\n\n2. **体重变化**：\n   - 如果您的体重在过去几个月内没有显著变化，这通常是一个积极的信号，表明您的体重管理良好。\n\n3. **饮食**：\n   - 由于您提到健康目标是维持，并且没有具体的饮食问题，这表明您的饮食习惯可能是平衡且健康的。\n\n4. **活动水平**：\n   - 您的活动水平被标记为轻度，这意味着您可能没有进行高强度的运动，但仍然保持一定的日常活动。\n\n5. **睡眠**：\n   - 虽然我没有您的具体睡眠数据，但保持规律的睡眠习惯和充足的睡眠对整体健康至关重要。\n\n6. **心理状态**：\n   - 没有提及具体的心理状态，但保持积极的心态和良好的情绪管理对健康非常重要。\n\n7. **社交和生活方式**：\n   - 您的社交活动和生活方式没有被详细说明，但一个支持性的社交网络和健康的生活方式（如不吸烟、适量饮酒）对健康有益。\n\n**以下是一些可能的分析点**：\n\n- **身体健康**：您的体重和BMI处于健康范围，没有提及任何具体的健康问题，这表明您的身体健康状况良好。\n\n- **生活习惯**：您的活动水平为轻度，如果这反映了您的日常活动量，那么您可能需要考虑增加身体活动来增强心血管健康和肌肉力量。\n\n- **睡眠质量**：如果您能够保持规律的睡眠习惯，并且没有睡眠问题，这将有助于您的整体健康。\n\n- **心理和情绪**：虽然您没有具体提到，但心理健康同样重要。确保您有良好的应对压力的策略，并且能够处理日常生活中的挑战。\n\n**建议**：\n\n- 继续维持健康的饮食和轻度至中度的身体活动。\n- 如果您有时间，可以考虑增加每周的锻炼次数，如快走、游泳或骑自行车。\n- 保持良好的睡眠卫生，确保有足够的睡眠，并且睡眠质量高。\n- 保持积极的心态，如果有压力或情绪问题，考虑寻求专业帮助。\n\n请记住，这只是一个基于有限信息的初步评估。如果您有任何健康上的疑问或担忧，建议咨询医疗专业人员以获得更详细的评估和建议。', '2026-03-09 18:00:06');
INSERT INTO `ai_chat` VALUES (40, 6, 1773052395533, 'system', '你是专业健康助手 HealthAI。以下是该用户的真实健康数据，请严格基于这些数据回答，给出个性化具体建议，不要泛泛而谈。\n\n【个人指标】\n身高：172.0cm | 体重：未记录 | BMI：未知\n健康目标：维持体重 | 目标体重：65.0kg | 活动水平：轻度活动\n近30天体重变化：-9.6kg\n\n【近7天饮食】\n  2026-03-04：1031kcal\n  2026-03-05：40kcal\n  2026-03-07：240kcal\n  2026-03-08：1107kcal\n  2026-03-09：1450kcal\n  今日breakfast：全麦吐司 200kcal\n  今日breakfast：荷包蛋 90kcal\n  今日breakfast：纯牛奶 135kcal\n  今日lunch：杂粮饭 180kcal\n  今日lunch：番茄炒蛋 165kcal\n  今日lunch：清炒菠菜 48kcal\n  今日dinner：烤三文鱼 238kcal\n  今日dinner：蒸南瓜 90kcal\n  今日dinner：生菜沙拉 38kcal\n  今日snack：香蕉 107kcal\n  今日snack：坚果（混合） 159kcal\n\n【近7天运动】\n  2026-03-03：动感单车 30分钟 强度high 消耗240.0kcal\n  2026-03-05：跑步 30分钟 强度high 消耗300.0kcal\n  2026-03-06：跑步 30分钟 强度high 消耗300.0kcal\n  2026-03-08：牛牛骑行 30分钟 强度moderate 消耗280.0kcal\n  2026-03-08：清晨快走 30分钟 强度moderate 消耗122.5kcal\n  2026-03-09：快走 30分钟 强度moderate 消耗328.0kcal\n\n【近7天睡眠】\n  2026-03-03：9.0小时 质量5/5\n  2026-03-04：8.3小时 质量4/5\n  2026-03-05：9.0小时 质量5/5\n  2026-03-06：8.3小时 质量4/5 醒1次\n  2026-03-07：8.0小时 质量4/5\n  2026-03-08：8.4小时 质量4/5\n\n【习惯打卡（7个）】\n  💧 每日饮水 2000ml：目标30天 连续1天\n  🍳 按时吃早餐：目标30天 连续1天\n  🚫 不喝含糖饮料：目标30天 连续1天\n  🥘 减少外卖，自己做饭：目标21天 连续1天\n  👟 每日步行 8000 步：目标30天 连续1天\n  🏃 早晨运动 30 分钟：目标30天 连续0天\n  🤸 睡前拉伸放松：目标21天 连续0天\n\n【回答要求】基于真实数据作答；数据为空时引导用户去记录；200字以内；适当使用 emoji；用中文回答。', '2026-03-09 18:33:16');
INSERT INTO `ai_chat` VALUES (41, 6, 1773052395533, 'user', '你好，请根据我的真实健康数据做一个简短的个人健康概况总结，并告诉我你可以帮助我什么。', '2026-03-09 18:33:16');
INSERT INTO `ai_chat` VALUES (42, 6, 1773052395533, 'assistant', '你好！根据你的健康数据，近30天你成功减重9.6kg，这表明你的饮食和运动计划正在起作用。不过，你的BMI和体重目前未知，建议你关注并记录。我发现你的饮食中高热量摄入集中在周末，建议平衡每日热量摄入。运动方面，你积极参与了多种活动，但睡眠质量有所波动，特别是醒眠次数增加。我可以帮助你制定更个性化的饮食计划、优化运动方案，并跟踪你的睡眠质量，助你更好地维持体重和改善整体健康。🌟', '2026-03-09 18:33:22');
INSERT INTO `ai_chat` VALUES (43, 6, 1773052395533, 'user', '我今天的饮食怎么样？', '2026-03-09 18:33:27');
INSERT INTO `ai_chat` VALUES (44, 6, 1773052395533, 'assistant', '今天的饮食中，你摄入了以下热量：\n\n- 早餐：全麦吐司 200kcal + 荷包蛋 90kcal + 纯牛奶 135kcal = 425kcal\n- 午餐：杂粮饭 180kcal + 番茄炒蛋 165kcal + 清炒菠菜 48kcal = 393kcal\n- 晚餐：烤三文鱼 238kcal + 蒸南瓜 90kcal + 生菜沙拉 38kcal = 366kcal\n- 加餐：香蕉 107kcal + 坚果（混合） 159kcal = 266kcal\n\n总计：425 + 393 + 366 + 266 = 1460kcal\n\n今天的饮食热量摄入较高，达到了1460kcal。建议你根据你的日常活动和目标体重调整饮食，确保摄入的热量与你的日常消耗相匹配。如果目标是维持体重65kg，你可能需要根据你的活动水平适当减少热量摄入。同时，注意营养均衡，确保摄入足够的蛋白质、纤维和微量营养素。🥗🍎', '2026-03-09 18:33:36');
INSERT INTO `ai_chat` VALUES (45, 6, 1773052395533, 'user', '好的谢谢你', '2026-03-09 18:36:53');
INSERT INTO `ai_chat` VALUES (46, 6, 1773052395533, 'assistant', '不客气！如果你有任何其他健康相关的问题或需要进一步的饮食、运动建议，随时可以问我。祝你健康每一天！🌟🏃‍♂️🍏', '2026-03-09 18:36:58');
INSERT INTO `ai_chat` VALUES (47, 6, 1773052395533, 'user', '11', '2026-03-09 18:52:04');
INSERT INTO `ai_chat` VALUES (48, 6, 1773052395533, 'assistant', '看起来你可能是在询问关于健康的问题，但我需要更多的上下文来提供准确的建议。请提供具体的问题或情况，这样我才能更好地帮助你。', '2026-03-09 18:52:07');
INSERT INTO `ai_chat` VALUES (49, 6, 1773052395533, 'user', '你是什么模型', '2026-03-09 19:09:39');
INSERT INTO `ai_chat` VALUES (50, 6, 1773052395533, 'assistant', '我是一个基于人工智能的语言模型，名为 ChatGLM。我是基于清华大学 KEG 实验室和智谱 AI 公司于 2024 年共同训练的语言模型 GLM-4 开发的，旨在通过自然语言处理技术，为用户提供各种信息查询和智能服务。', '2026-03-09 19:09:44');

-- ----------------------------
-- Table structure for diet_record
-- ----------------------------
DROP TABLE IF EXISTS `diet_record`;
CREATE TABLE `diet_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `record_date` date NOT NULL COMMENT '记录日期',
  `meal_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '餐次：breakfast / lunch / dinner / snack',
  `food_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '食物名称',
  `amount_g` decimal(6, 1) NULL DEFAULT NULL COMMENT '食用量 g',
  `calories` decimal(6, 1) NULL DEFAULT NULL COMMENT '热量 kcal',
  `protein_g` decimal(5, 1) NULL DEFAULT NULL COMMENT '蛋白质 g',
  `carb_g` decimal(5, 1) NULL DEFAULT NULL COMMENT '碳水化合物 g',
  `fat_g` decimal(5, 1) NULL DEFAULT NULL COMMENT '脂肪 g',
  `ai_advice` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'AI 个性化饮食建议',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_date`(`user_id` ASC, `record_date` ASC) USING BTREE,
  CONSTRAINT `fk_diet_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 96 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '饮食记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of diet_record
-- ----------------------------
INSERT INTO `diet_record` VALUES (1, 6, '2026-03-04', 'breakfast', '燕麦粥', 150.0, 165.0, 6.0, 28.0, 3.0, NULL, '2026-03-04 23:47:13');
INSERT INTO `diet_record` VALUES (2, 6, '2026-03-04', 'breakfast', '水煮蛋', 60.0, 78.0, 6.5, 0.5, 5.0, NULL, '2026-03-04 23:47:13');
INSERT INTO `diet_record` VALUES (3, 6, '2026-03-04', 'breakfast', '低脂牛奶', 250.0, 110.0, 8.5, 12.0, 2.5, NULL, '2026-03-04 23:47:13');
INSERT INTO `diet_record` VALUES (4, 6, '2026-03-04', 'lunch', '鸡胸肉（清蒸）', 150.0, 165.0, 31.0, 0.0, 3.6, NULL, '2026-03-04 23:47:13');
INSERT INTO `diet_record` VALUES (5, 6, '2026-03-04', 'lunch', '糙米饭', 150.0, 195.0, 4.0, 43.0, 1.5, NULL, '2026-03-04 23:47:13');
INSERT INTO `diet_record` VALUES (6, 6, '2026-03-04', 'lunch', '西兰花', 200.0, 68.0, 5.7, 11.0, 0.8, NULL, '2026-03-04 23:47:13');
INSERT INTO `diet_record` VALUES (7, 6, '2026-03-04', 'dinner', '三文鱼（烤）', 120.0, 250.0, 24.0, 0.0, 16.0, NULL, '2026-03-04 23:47:13');
INSERT INTO `diet_record` VALUES (8, 6, '2026-03-05', 'dinner', '生菜沙拉', 200.0, 40.0, 2.0, 7.0, 0.5, NULL, '2026-03-04 23:47:13');
INSERT INTO `diet_record` VALUES (9, 6, '2026-03-07', 'dinner', '生菜沙拉', 200.0, 40.0, 2.0, 7.0, 0.5, NULL, '2026-03-04 23:47:13');
INSERT INTO `diet_record` VALUES (10, 6, '2026-03-07', 'lunch', '鸡肉', 500.0, 200.0, 20.0, 10.0, 2.0, NULL, '2026-03-07 17:25:50');
INSERT INTO `diet_record` VALUES (11, 6, '2026-03-08', 'breakfast', '燕麦粥', 150.0, 165.0, 6.0, 28.0, 3.0, NULL, '2026-03-08 07:30:00');
INSERT INTO `diet_record` VALUES (12, 6, '2026-03-08', 'breakfast', '水煮蛋', 60.0, 78.0, 6.5, 0.5, 5.0, NULL, '2026-03-08 07:30:00');
INSERT INTO `diet_record` VALUES (13, 6, '2026-03-08', 'breakfast', '低脂牛奶', 250.0, 110.0, 8.5, 12.0, 2.5, NULL, '2026-03-08 07:30:00');
INSERT INTO `diet_record` VALUES (14, 6, '2026-03-08', 'lunch', '糙米饭', 150.0, 195.0, 4.0, 43.0, 1.5, NULL, '2026-03-08 12:00:00');
INSERT INTO `diet_record` VALUES (15, 6, '2026-03-08', 'lunch', '清蒸鸡胸肉', 150.0, 165.0, 31.0, 0.0, 3.6, NULL, '2026-03-08 12:00:00');
INSERT INTO `diet_record` VALUES (16, 6, '2026-03-08', 'lunch', '炒西兰花', 200.0, 68.0, 5.7, 11.0, 0.8, NULL, '2026-03-08 12:00:00');
INSERT INTO `diet_record` VALUES (19, 6, '2026-03-08', 'dinner', '水煮虾', 120.0, 122.0, 23.2, 1.8, 1.4, NULL, '2026-03-08 18:30:00');
INSERT INTO `diet_record` VALUES (20, 6, '2026-03-08', 'dinner', '凉拌黄瓜', 150.0, 24.0, 1.2, 4.5, 0.2, NULL, '2026-03-08 18:30:00');
INSERT INTO `diet_record` VALUES (21, 6, '2026-03-08', 'snack', '苹果', 200.0, 96.0, 0.4, 25.0, 0.3, NULL, '2026-03-08 15:00:00');
INSERT INTO `diet_record` VALUES (23, 6, '2026-03-09', 'breakfast', '全麦吐司', 80.0, 200.0, 7.0, 38.0, 2.5, NULL, '2026-03-09 07:20:00');
INSERT INTO `diet_record` VALUES (25, 6, '2026-03-09', 'breakfast', '纯牛奶', 250.0, 135.0, 8.0, 11.5, 5.0, NULL, '2026-03-09 07:20:00');
INSERT INTO `diet_record` VALUES (26, 6, '2026-03-09', 'lunch', '杂粮饭', 150.0, 180.0, 4.5, 39.0, 1.2, NULL, '2026-03-09 12:00:00');
INSERT INTO `diet_record` VALUES (27, 6, '2026-03-09', 'lunch', '番茄炒蛋', 200.0, 165.0, 8.5, 9.0, 10.5, NULL, '2026-03-09 12:00:00');
INSERT INTO `diet_record` VALUES (28, 6, '2026-03-09', 'lunch', '清炒菠菜', 150.0, 48.0, 4.0, 5.5, 1.5, NULL, '2026-03-09 12:00:00');
INSERT INTO `diet_record` VALUES (30, 6, '2026-03-09', 'dinner', '烤三文鱼', 120.0, 238.0, 24.5, 0.0, 15.5, NULL, '2026-03-09 18:30:00');
INSERT INTO `diet_record` VALUES (31, 6, '2026-03-09', 'dinner', '蒸南瓜', 200.0, 90.0, 2.2, 22.0, 0.2, NULL, '2026-03-09 18:30:00');
INSERT INTO `diet_record` VALUES (32, 6, '2026-03-09', 'dinner', '生菜沙拉', 150.0, 38.0, 2.0, 6.0, 0.5, NULL, '2026-03-09 18:30:00');
INSERT INTO `diet_record` VALUES (33, 6, '2026-03-09', 'snack', '香蕉', 120.0, 107.0, 1.3, 27.0, 0.4, NULL, '2026-03-09 10:00:00');
INSERT INTO `diet_record` VALUES (34, 6, '2026-03-09', 'snack', '坚果（混合）', 25.0, 159.0, 4.0, 6.0, 13.5, NULL, '2026-03-09 15:30:00');
INSERT INTO `diet_record` VALUES (35, 6, '2026-03-10', 'breakfast', '皮蛋瘦肉粥', 250.0, 195.0, 10.5, 28.0, 4.5, NULL, '2026-03-10 07:40:00');
INSERT INTO `diet_record` VALUES (36, 6, '2026-03-10', 'breakfast', '拌黄瓜', 80.0, 16.0, 0.8, 3.0, 0.1, NULL, '2026-03-10 07:40:00');
INSERT INTO `diet_record` VALUES (37, 6, '2026-03-10', 'lunch', '白米饭', 150.0, 174.0, 3.2, 39.0, 0.3, NULL, '2026-03-10 12:00:00');
INSERT INTO `diet_record` VALUES (38, 6, '2026-03-10', 'lunch', '宫保鸡丁', 200.0, 290.0, 22.0, 14.0, 16.0, NULL, '2026-03-10 12:00:00');
INSERT INTO `diet_record` VALUES (39, 6, '2026-03-10', 'lunch', '凉拌木耳', 100.0, 43.0, 1.5, 8.0, 0.8, NULL, '2026-03-10 12:00:00');
INSERT INTO `diet_record` VALUES (40, 6, '2026-03-10', 'lunch', '紫菜蛋花汤', 200.0, 55.0, 4.5, 4.0, 2.0, NULL, '2026-03-10 12:00:00');
INSERT INTO `diet_record` VALUES (41, 6, '2026-03-10', 'dinner', '荞麦面', 100.0, 144.0, 5.8, 30.0, 1.0, NULL, '2026-03-10 18:30:00');
INSERT INTO `diet_record` VALUES (42, 6, '2026-03-10', 'dinner', '白灼虾', 150.0, 153.0, 29.0, 2.2, 1.8, NULL, '2026-03-10 18:30:00');
INSERT INTO `diet_record` VALUES (43, 6, '2026-03-10', 'dinner', '蒜蓉西兰花', 200.0, 80.0, 6.5, 12.0, 1.5, NULL, '2026-03-10 18:30:00');
INSERT INTO `diet_record` VALUES (44, 6, '2026-03-10', 'snack', '橙子', 200.0, 94.0, 1.8, 22.0, 0.2, NULL, '2026-03-10 15:00:00');
INSERT INTO `diet_record` VALUES (45, 6, '2026-03-10', 'snack', '低脂芝士片', 25.0, 72.0, 5.5, 2.0, 4.5, NULL, '2026-03-10 10:00:00');
INSERT INTO `diet_record` VALUES (46, 6, '2026-03-11', 'breakfast', '燕麦片（牛奶冲）', 180.0, 215.0, 10.0, 35.0, 4.5, NULL, '2026-03-11 07:30:00');
INSERT INTO `diet_record` VALUES (47, 6, '2026-03-11', 'breakfast', '水煮蛋', 60.0, 78.0, 6.5, 0.5, 5.0, NULL, '2026-03-11 07:30:00');
INSERT INTO `diet_record` VALUES (48, 6, '2026-03-11', 'breakfast', '蓝莓', 100.0, 57.0, 0.7, 14.5, 0.3, NULL, '2026-03-11 07:30:00');
INSERT INTO `diet_record` VALUES (49, 6, '2026-03-11', 'lunch', '糙米饭', 150.0, 195.0, 4.0, 43.0, 1.5, NULL, '2026-03-11 12:00:00');
INSERT INTO `diet_record` VALUES (50, 6, '2026-03-11', 'lunch', '红烧豆腐', 200.0, 175.0, 12.0, 10.0, 10.0, NULL, '2026-03-11 12:00:00');
INSERT INTO `diet_record` VALUES (51, 6, '2026-03-11', 'lunch', '清炒油麦菜', 150.0, 45.0, 3.5, 6.0, 1.0, NULL, '2026-03-11 12:00:00');
INSERT INTO `diet_record` VALUES (52, 6, '2026-03-11', 'lunch', '冬瓜排骨汤', 300.0, 155.0, 12.0, 8.0, 8.0, NULL, '2026-03-11 12:00:00');
INSERT INTO `diet_record` VALUES (53, 6, '2026-03-11', 'dinner', '杂粮馒头', 100.0, 230.0, 8.0, 47.0, 1.5, NULL, '2026-03-11 18:30:00');
INSERT INTO `diet_record` VALUES (54, 6, '2026-03-11', 'dinner', '清蒸鲈鱼', 150.0, 148.0, 20.5, 0.5, 6.5, NULL, '2026-03-11 18:30:00');
INSERT INTO `diet_record` VALUES (55, 6, '2026-03-11', 'dinner', '炒莴笋', 150.0, 38.0, 2.0, 6.5, 0.5, NULL, '2026-03-11 18:30:00');
INSERT INTO `diet_record` VALUES (56, 6, '2026-03-11', 'snack', '核桃', 20.0, 131.0, 3.0, 2.5, 13.0, NULL, '2026-03-11 15:00:00');
INSERT INTO `diet_record` VALUES (57, 6, '2026-03-11', 'snack', '脱脂牛奶', 200.0, 68.0, 6.6, 9.5, 0.2, NULL, '2026-03-11 10:00:00');
INSERT INTO `diet_record` VALUES (58, 6, '2026-03-11', 'snack', '草莓', 150.0, 48.0, 1.0, 11.5, 0.4, NULL, '2026-03-11 20:00:00');
INSERT INTO `diet_record` VALUES (59, 6, '2026-03-12', 'breakfast', '全麦面包', 80.0, 192.0, 7.5, 36.0, 2.8, NULL, '2026-03-12 07:30:00');
INSERT INTO `diet_record` VALUES (60, 6, '2026-03-12', 'breakfast', '水煮蛋', 60.0, 78.0, 6.5, 0.5, 5.0, NULL, '2026-03-12 07:30:00');
INSERT INTO `diet_record` VALUES (61, 6, '2026-03-12', 'breakfast', '黑咖啡（无糖）', 200.0, 5.0, 0.3, 0.5, 0.0, NULL, '2026-03-12 07:30:00');
INSERT INTO `diet_record` VALUES (62, 6, '2026-03-12', 'lunch', '藜麦饭', 130.0, 180.0, 6.5, 33.0, 3.0, NULL, '2026-03-12 12:00:00');
INSERT INTO `diet_record` VALUES (63, 6, '2026-03-12', 'lunch', '蒸鸡胸肉', 150.0, 165.0, 31.0, 0.0, 3.6, NULL, '2026-03-12 12:00:00');
INSERT INTO `diet_record` VALUES (64, 6, '2026-03-12', 'lunch', '凉拌菠菜', 150.0, 52.0, 4.5, 7.0, 1.0, NULL, '2026-03-12 12:00:00');
INSERT INTO `diet_record` VALUES (65, 6, '2026-03-12', 'lunch', '番茄汤', 200.0, 52.0, 2.5, 9.5, 0.8, NULL, '2026-03-12 12:00:00');
INSERT INTO `diet_record` VALUES (66, 6, '2026-03-12', 'dinner', '南瓜粥', 300.0, 105.0, 2.5, 24.0, 0.5, NULL, '2026-03-12 18:30:00');
INSERT INTO `diet_record` VALUES (67, 6, '2026-03-12', 'dinner', '清蒸豆腐', 200.0, 118.0, 10.5, 3.5, 6.5, NULL, '2026-03-12 18:30:00');
INSERT INTO `diet_record` VALUES (68, 6, '2026-03-12', 'dinner', '蒜炒空心菜', 150.0, 48.0, 3.0, 7.0, 1.0, NULL, '2026-03-12 18:30:00');
INSERT INTO `diet_record` VALUES (69, 6, '2026-03-12', 'snack', '猕猴桃', 150.0, 90.0, 1.5, 21.5, 0.5, NULL, '2026-03-12 15:00:00');
INSERT INTO `diet_record` VALUES (70, 6, '2026-03-12', 'snack', '无糖希腊酸奶', 100.0, 59.0, 7.0, 3.5, 1.5, NULL, '2026-03-12 10:00:00');
INSERT INTO `diet_record` VALUES (71, 6, '2026-03-13', 'breakfast', '皮蛋瘦肉粥', 250.0, 195.0, 10.5, 28.0, 4.5, NULL, '2026-03-13 07:30:00');
INSERT INTO `diet_record` VALUES (72, 6, '2026-03-13', 'breakfast', '小笼包', 80.0, 188.0, 8.0, 26.0, 6.5, NULL, '2026-03-13 07:30:00');
INSERT INTO `diet_record` VALUES (73, 6, '2026-03-13', 'lunch', '白米饭', 150.0, 174.0, 3.2, 39.0, 0.3, NULL, '2026-03-13 12:00:00');
INSERT INTO `diet_record` VALUES (74, 6, '2026-03-13', 'lunch', '水煮牛肉', 150.0, 258.0, 28.5, 5.5, 13.5, NULL, '2026-03-13 12:00:00');
INSERT INTO `diet_record` VALUES (75, 6, '2026-03-13', 'lunch', '炒时蔬', 200.0, 65.0, 3.0, 10.0, 2.0, NULL, '2026-03-13 12:00:00');
INSERT INTO `diet_record` VALUES (76, 6, '2026-03-13', 'lunch', '玉米排骨汤', 300.0, 210.0, 15.0, 18.0, 8.5, NULL, '2026-03-13 12:00:00');
INSERT INTO `diet_record` VALUES (77, 6, '2026-03-13', 'dinner', '杂粮饭', 120.0, 145.0, 3.5, 31.0, 0.8, NULL, '2026-03-13 18:30:00');
INSERT INTO `diet_record` VALUES (78, 6, '2026-03-13', 'dinner', '清蒸鲈鱼', 150.0, 148.0, 20.5, 0.5, 6.5, NULL, '2026-03-13 18:30:00');
INSERT INTO `diet_record` VALUES (79, 6, '2026-03-13', 'dinner', '清炒芦笋', 150.0, 47.0, 3.5, 7.5, 0.5, NULL, '2026-03-13 18:30:00');
INSERT INTO `diet_record` VALUES (80, 6, '2026-03-13', 'snack', '苹果', 200.0, 96.0, 0.4, 25.0, 0.3, NULL, '2026-03-13 10:00:00');
INSERT INTO `diet_record` VALUES (81, 6, '2026-03-13', 'snack', '杏仁', 20.0, 116.0, 4.0, 3.5, 10.0, NULL, '2026-03-13 15:30:00');
INSERT INTO `diet_record` VALUES (82, 6, '2026-03-13', 'snack', '低脂牛奶', 200.0, 88.0, 6.8, 9.2, 2.0, NULL, '2026-03-13 20:30:00');
INSERT INTO `diet_record` VALUES (83, 6, '2026-03-14', 'breakfast', '鸡蛋饼', 120.0, 285.0, 10.5, 35.0, 11.0, NULL, '2026-03-14 08:30:00');
INSERT INTO `diet_record` VALUES (84, 6, '2026-03-14', 'breakfast', '豆浆（无糖）', 300.0, 105.0, 8.5, 10.5, 2.5, NULL, '2026-03-14 08:30:00');
INSERT INTO `diet_record` VALUES (85, 6, '2026-03-14', 'lunch', '杂粮饭', 150.0, 180.0, 4.5, 39.0, 1.2, NULL, '2026-03-14 12:30:00');
INSERT INTO `diet_record` VALUES (86, 6, '2026-03-14', 'lunch', '红烧鸡翅', 200.0, 320.0, 22.0, 8.0, 22.0, NULL, '2026-03-14 12:30:00');
INSERT INTO `diet_record` VALUES (87, 6, '2026-03-14', 'lunch', '清炒莴笋', 150.0, 38.0, 2.0, 6.5, 0.5, NULL, '2026-03-14 12:30:00');
INSERT INTO `diet_record` VALUES (88, 6, '2026-03-14', 'lunch', '冬瓜汤', 300.0, 48.0, 2.0, 9.0, 0.5, NULL, '2026-03-14 12:30:00');
INSERT INTO `diet_record` VALUES (89, 6, '2026-03-14', 'dinner', '全麦面条（拌）', 100.0, 152.0, 5.5, 30.5, 1.5, NULL, '2026-03-14 18:30:00');
INSERT INTO `diet_record` VALUES (90, 6, '2026-03-14', 'dinner', '卤牛腱', 100.0, 178.0, 25.0, 2.5, 7.5, NULL, '2026-03-14 18:30:00');
INSERT INTO `diet_record` VALUES (91, 6, '2026-03-14', 'dinner', '拌黄瓜海带', 150.0, 55.0, 2.5, 10.0, 0.8, NULL, '2026-03-14 18:30:00');
INSERT INTO `diet_record` VALUES (92, 6, '2026-03-14', 'snack', '香蕉', 120.0, 107.0, 1.3, 27.0, 0.4, NULL, '2026-03-14 10:30:00');
INSERT INTO `diet_record` VALUES (93, 6, '2026-03-14', 'snack', '原味爆米花', 30.0, 113.0, 1.8, 22.0, 2.5, NULL, '2026-03-14 15:00:00');
INSERT INTO `diet_record` VALUES (94, 6, '2026-03-14', 'snack', '脱脂牛奶', 200.0, 68.0, 6.6, 9.5, 0.2, NULL, '2026-03-14 21:00:00');
INSERT INTO `diet_record` VALUES (95, 6, '2026-03-08', 'snack', '香蕉', 50.0, 84.0, 0.7, 21.5, 0.3, NULL, '2026-03-08 13:51:52');

-- ----------------------------
-- Table structure for exercise_record
-- ----------------------------
DROP TABLE IF EXISTS `exercise_record`;
CREATE TABLE `exercise_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `record_date` date NOT NULL COMMENT '运动日期',
  `exercise_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '运动名称',
  `exercise_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'other' COMMENT '运动类型：walking / running / cycling / gym / yoga / other',
  `duration_min` int NULL DEFAULT NULL COMMENT '运动时长 分钟',
  `steps` int NULL DEFAULT NULL COMMENT '当日步数',
  `calories_burned` decimal(6, 1) NULL DEFAULT NULL COMMENT '消耗热量 kcal',
  `intensity` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'moderate' COMMENT '运动强度：low / moderate / high',
  `note` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `ai_plan` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'AI 运动计划建议',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_date`(`user_id` ASC, `record_date` ASC) USING BTREE,
  CONSTRAINT `fk_exercise_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 76 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '运动记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of exercise_record
-- ----------------------------
INSERT INTO `exercise_record` VALUES (1, 6, '2026-03-02', '力量训练', 'gym', 45, NULL, 200.0, 'moderate', NULL, NULL, '2026-03-04 23:47:13');
INSERT INTO `exercise_record` VALUES (2, 6, '2026-03-03', '动感单车', 'cycling', 30, NULL, 240.0, 'high', NULL, NULL, '2026-03-04 23:47:13');
INSERT INTO `exercise_record` VALUES (4, 6, '2026-03-06', '跑步', 'running', 30, 9000, 300.0, 'high', NULL, NULL, '2026-03-04 23:47:13');
INSERT INTO `exercise_record` VALUES (5, 6, '2026-03-05', '跑步', 'running', 30, 9000, 300.0, 'high', NULL, NULL, '2026-03-04 23:47:13');
INSERT INTO `exercise_record` VALUES (6, 6, '2026-03-01', '跑步', 'running', 30, 9000, 300.0, 'high', NULL, NULL, '2026-03-04 23:47:13');
INSERT INTO `exercise_record` VALUES (7, 6, '2026-03-08', '牛牛骑行', 'cycling', 30, NULL, 280.0, 'moderate', NULL, NULL, '2026-03-08 14:42:13');
INSERT INTO `exercise_record` VALUES (9, 6, '2026-03-08', '清晨快走', 'walking', 30, NULL, 122.5, 'moderate', NULL, NULL, '2026-03-08 15:02:47');
INSERT INTO `exercise_record` VALUES (10, 6, '2026-03-09', '快走', 'running', 30, 9000, 328.0, 'moderate', NULL, NULL, '2026-03-09 10:54:29');
INSERT INTO `exercise_record` VALUES (11, 6, '2026-03-10', '骑行', 'cycling', 36, NULL, 221.1, 'moderate', '出汗了', NULL, '2026-03-10 06:15:00');
INSERT INTO `exercise_record` VALUES (12, 6, '2026-03-11', '俯卧撑', 'gym', 47, NULL, 223.1, 'moderate', '', NULL, '2026-03-11 09:45:00');
INSERT INTO `exercise_record` VALUES (13, 6, '2026-03-12', '清晨快走', 'walking', 18, 4803, 60.9, 'low', '感觉很好', NULL, '2026-03-12 09:00:00');
INSERT INTO `exercise_record` VALUES (14, 6, '2026-03-13', '哑铃训练', 'gym', 42, NULL, 181.5, 'moderate', '出汗了', NULL, '2026-03-13 08:45:00');
INSERT INTO `exercise_record` VALUES (15, 6, '2026-03-16', '俯卧撑', 'gym', 39, NULL, 169.5, 'moderate', '', NULL, '2026-03-16 07:30:00');
INSERT INTO `exercise_record` VALUES (16, 6, '2026-03-18', '深蹲', 'gym', 43, NULL, 261.2, 'high', '坚持完成', NULL, '2026-03-18 09:00:00');
INSERT INTO `exercise_record` VALUES (17, 6, '2026-03-19', '骑行', 'cycling', 35, NULL, 206.6, 'moderate', '感觉很好', NULL, '2026-03-19 08:45:00');
INSERT INTO `exercise_record` VALUES (18, 6, '2026-03-20', '力量训练', 'gym', 48, NULL, 229.4, 'moderate', '出汗了', NULL, '2026-03-20 07:00:00');
INSERT INTO `exercise_record` VALUES (19, 6, '2026-03-22', '动感单车', 'cycling', 33, NULL, 295.6, 'high', '', NULL, '2026-03-22 10:15:00');
INSERT INTO `exercise_record` VALUES (20, 6, '2026-03-23', '深蹲', 'gym', 51, NULL, 329.9, 'high', '状态不错', NULL, '2026-03-23 08:45:00');
INSERT INTO `exercise_record` VALUES (21, 6, '2026-03-24', '骑行', 'cycling', 42, NULL, 251.1, 'moderate', '', NULL, '2026-03-24 09:45:00');
INSERT INTO `exercise_record` VALUES (22, 6, '2026-03-25', '卧推', 'gym', 30, NULL, 166.6, 'high', '有点累', NULL, '2026-03-25 09:45:00');
INSERT INTO `exercise_record` VALUES (23, 6, '2026-03-27', '深蹲', 'gym', 44, NULL, 286.5, 'high', '出汗了', NULL, '2026-03-27 09:45:00');
INSERT INTO `exercise_record` VALUES (24, 6, '2026-03-29', '俯卧撑', 'gym', 40, NULL, 178.8, 'moderate', '出汗了', NULL, '2026-03-29 07:45:00');
INSERT INTO `exercise_record` VALUES (25, 6, '2026-03-30', '哑铃训练', 'gym', 60, NULL, 266.8, 'moderate', '状态不错', NULL, '2026-03-30 09:00:00');
INSERT INTO `exercise_record` VALUES (26, 6, '2026-04-01', '哑铃训练', 'gym', 53, NULL, 252.1, 'moderate', '', NULL, '2026-04-01 07:45:00');
INSERT INTO `exercise_record` VALUES (27, 6, '2026-04-02', '动感单车', 'cycling', 38, NULL, 344.5, 'high', '', NULL, '2026-04-02 06:15:00');
INSERT INTO `exercise_record` VALUES (28, 6, '2026-04-03', '力量训练', 'gym', 54, NULL, 272.0, 'moderate', '', NULL, '2026-04-03 08:30:00');
INSERT INTO `exercise_record` VALUES (29, 6, '2026-04-04', '骑行', 'cycling', 38, NULL, 230.7, 'moderate', '出汗了', NULL, '2026-04-04 10:15:00');
INSERT INTO `exercise_record` VALUES (30, 6, '2026-04-06', '俯卧撑', 'gym', 58, NULL, 269.0, 'moderate', '坚持完成', NULL, '2026-04-06 08:00:00');
INSERT INTO `exercise_record` VALUES (31, 6, '2026-04-07', '跑步', 'running', 45, 8800, 376.3, 'moderate', '坚持完成', NULL, '2026-04-07 08:45:00');
INSERT INTO `exercise_record` VALUES (32, 6, '2026-04-08', '俯卧撑', 'gym', 55, NULL, 235.5, 'moderate', '坚持完成', NULL, '2026-04-08 06:00:00');
INSERT INTO `exercise_record` VALUES (33, 6, '2026-04-10', '卧推', 'gym', 50, NULL, 293.0, 'high', '出汗了', NULL, '2026-04-10 06:00:00');
INSERT INTO `exercise_record` VALUES (34, 6, '2026-04-11', '骑行', 'cycling', 29, NULL, 172.6, 'moderate', '感觉很好', NULL, '2026-04-11 07:45:00');
INSERT INTO `exercise_record` VALUES (35, 6, '2026-04-13', '哑铃训练', 'gym', 48, NULL, 216.7, 'moderate', '感觉很好', NULL, '2026-04-13 09:30:00');
INSERT INTO `exercise_record` VALUES (36, 6, '2026-04-14', '清晨快走', 'walking', 32, 5601, 110.2, 'low', '出汗了', NULL, '2026-04-14 07:00:00');
INSERT INTO `exercise_record` VALUES (37, 6, '2026-04-16', '跑步', 'running', 35, 11191, 289.5, 'moderate', '出汗了', NULL, '2026-04-16 06:15:00');
INSERT INTO `exercise_record` VALUES (38, 6, '2026-04-17', '俯卧撑', 'gym', 58, NULL, 280.1, 'moderate', '坚持完成', NULL, '2026-04-17 07:15:00');
INSERT INTO `exercise_record` VALUES (39, 6, '2026-04-18', '慢跑', 'running', 33, 7139, 209.7, 'low', '有点累', NULL, '2026-04-18 09:15:00');
INSERT INTO `exercise_record` VALUES (40, 6, '2026-04-19', '跑步', 'running', 35, 10676, 302.4, 'moderate', '感觉很好', NULL, '2026-04-19 10:30:00');
INSERT INTO `exercise_record` VALUES (41, 6, '2026-04-20', '俯卧撑', 'gym', 45, NULL, 200.7, 'moderate', '', NULL, '2026-04-20 08:00:00');
INSERT INTO `exercise_record` VALUES (42, 6, '2026-04-21', '清晨快走', 'walking', 29, 7342, 103.9, 'low', '有点累', NULL, '2026-04-21 07:00:00');
INSERT INTO `exercise_record` VALUES (43, 6, '2026-04-22', '卧推', 'gym', 47, NULL, 290.4, 'high', '状态不错', NULL, '2026-04-22 07:00:00');
INSERT INTO `exercise_record` VALUES (44, 6, '2026-04-23', '骑行', 'cycling', 43, NULL, 246.2, 'moderate', '出汗了', NULL, '2026-04-23 08:30:00');
INSERT INTO `exercise_record` VALUES (45, 6, '2026-04-24', '卧推', 'gym', 33, NULL, 212.4, 'high', '', NULL, '2026-04-24 07:00:00');
INSERT INTO `exercise_record` VALUES (46, 6, '2026-04-27', '平板支撑', 'gym', 33, NULL, 132.1, 'moderate', '状态不错', NULL, '2026-04-27 08:00:00');
INSERT INTO `exercise_record` VALUES (47, 6, '2026-04-29', '卧推', 'gym', 32, NULL, 177.1, 'high', '', NULL, '2026-04-29 08:45:00');
INSERT INTO `exercise_record` VALUES (48, 6, '2026-04-30', '跑步', 'running', 20, 4768, 155.1, 'moderate', '感觉很好', NULL, '2026-04-30 08:30:00');
INSERT INTO `exercise_record` VALUES (49, 6, '2026-05-01', '平板支撑', 'gym', 52, NULL, 211.8, 'moderate', '', NULL, '2026-05-01 09:30:00');
INSERT INTO `exercise_record` VALUES (50, 6, '2026-05-04', '力量训练', 'gym', 51, NULL, 249.9, 'moderate', '状态不错', NULL, '2026-05-04 08:45:00');
INSERT INTO `exercise_record` VALUES (51, 6, '2026-05-06', '平板支撑', 'gym', 52, NULL, 205.9, 'moderate', '有点累', NULL, '2026-05-06 06:30:00');
INSERT INTO `exercise_record` VALUES (52, 6, '2026-05-07', '清晨快走', 'walking', 24, 6612, 87.6, 'low', '', NULL, '2026-05-07 06:30:00');
INSERT INTO `exercise_record` VALUES (53, 6, '2026-05-08', '平板支撑', 'gym', 33, NULL, 124.9, 'moderate', '', NULL, '2026-05-08 06:00:00');
INSERT INTO `exercise_record` VALUES (54, 6, '2026-05-09', '平板支撑', 'gym', 49, NULL, 200.6, 'moderate', '坚持完成', NULL, '2026-05-09 09:00:00');
INSERT INTO `exercise_record` VALUES (55, 6, '2026-05-11', '深蹲', 'gym', 42, NULL, 261.6, 'high', '', NULL, '2026-05-11 09:15:00');
INSERT INTO `exercise_record` VALUES (56, 6, '2026-05-12', '清晨快走', 'walking', 36, 8434, 130.4, 'low', '', NULL, '2026-05-12 09:30:00');
INSERT INTO `exercise_record` VALUES (57, 6, '2026-05-13', '力量训练', 'gym', 38, NULL, 191.3, 'moderate', '有点累', NULL, '2026-05-13 09:30:00');
INSERT INTO `exercise_record` VALUES (58, 6, '2026-05-14', '骑行', 'cycling', 22, NULL, 139.2, 'moderate', '有点累', NULL, '2026-05-14 06:30:00');
INSERT INTO `exercise_record` VALUES (59, 6, '2026-05-15', '平板支撑', 'gym', 40, NULL, 148.6, 'moderate', '感觉很好', NULL, '2026-05-15 06:15:00');
INSERT INTO `exercise_record` VALUES (60, 6, '2026-05-16', '深蹲', 'gym', 51, NULL, 332.0, 'high', '有点累', NULL, '2026-05-16 08:45:00');
INSERT INTO `exercise_record` VALUES (61, 6, '2026-05-18', '卧推', 'gym', 40, NULL, 253.9, 'high', '感觉很好', NULL, '2026-05-18 08:30:00');
INSERT INTO `exercise_record` VALUES (62, 6, '2026-05-19', '骑行', 'cycling', 45, NULL, 268.9, 'moderate', '', NULL, '2026-05-19 08:15:00');
INSERT INTO `exercise_record` VALUES (63, 6, '2026-05-20', '哑铃训练', 'gym', 45, NULL, 215.3, 'moderate', '', NULL, '2026-05-20 08:45:00');
INSERT INTO `exercise_record` VALUES (64, 6, '2026-05-21', '清晨快走', 'walking', 24, 9988, 82.3, 'low', '', NULL, '2026-05-21 08:15:00');
INSERT INTO `exercise_record` VALUES (65, 6, '2026-05-23', '深蹲', 'gym', 57, NULL, 391.2, 'high', '坚持完成', NULL, '2026-05-23 09:00:00');
INSERT INTO `exercise_record` VALUES (66, 6, '2026-05-26', '跑步', 'running', 36, 5162, 269.8, 'moderate', '出汗了', NULL, '2026-05-26 09:30:00');
INSERT INTO `exercise_record` VALUES (67, 6, '2026-05-27', '力量训练', 'gym', 53, NULL, 268.9, 'moderate', '状态不错', NULL, '2026-05-27 07:15:00');
INSERT INTO `exercise_record` VALUES (68, 6, '2026-05-28', '慢跑', 'running', 31, 7183, 175.1, 'low', '感觉很好', NULL, '2026-05-28 07:00:00');
INSERT INTO `exercise_record` VALUES (69, 6, '2026-05-30', '拉伸放松', 'yoga', 39, NULL, 84.0, 'low', '', NULL, '2026-05-30 08:00:00');
INSERT INTO `exercise_record` VALUES (70, 6, '2026-06-01', '力量训练', 'gym', 58, NULL, 272.2, 'moderate', '', NULL, '2026-06-01 06:30:00');
INSERT INTO `exercise_record` VALUES (71, 6, '2026-06-02', '跑步', 'running', 37, 8997, 279.6, 'moderate', '', NULL, '2026-06-02 07:15:00');
INSERT INTO `exercise_record` VALUES (72, 6, '2026-06-04', '清晨快走', 'walking', 27, 6469, 90.9, 'low', '感觉很好', NULL, '2026-06-04 06:30:00');
INSERT INTO `exercise_record` VALUES (73, 6, '2026-06-06', '慢跑', 'running', 27, 9599, 170.5, 'low', '', NULL, '2026-06-06 10:30:00');
INSERT INTO `exercise_record` VALUES (74, 6, '2026-06-07', '哑铃训练', 'gym', 55, NULL, 247.3, 'moderate', '', NULL, '2026-06-07 09:30:00');
INSERT INTO `exercise_record` VALUES (75, 6, '2026-03-09', 'running', 'running', 30, NULL, 280.0, 'moderate', NULL, NULL, '2026-03-09 19:09:57');

-- ----------------------------
-- Table structure for habit
-- ----------------------------
DROP TABLE IF EXISTS `habit`;
CREATE TABLE `habit`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL DEFAULT 0 COMMENT '所属用户ID（0=系统预设）',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '习惯名称',
  `icon` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '✅' COMMENT '图标 Emoji',
  `category` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'other' COMMENT '分类：diet / exercise / sleep / mental / other',
  `target_days` int NOT NULL DEFAULT 21 COMMENT '目标坚持天数',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-启用  0-停用',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序权重',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_status`(`user_id` ASC, `status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 95 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '习惯定义表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of habit
-- ----------------------------
INSERT INTO `habit` VALUES (10, 2, '俯卧撑50个', '⭐', 'other', 30, 1, 0, '2026-03-08 17:49:46');
INSERT INTO `habit` VALUES (11, 0, '每日饮水 2000ml', '💧', 'diet', 30, 1, 1, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (12, 0, '按时吃早餐', '🍳', 'diet', 30, 1, 2, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (13, 0, '不喝含糖饮料', '🚫', 'diet', 30, 1, 3, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (14, 0, '减少外卖，自己做饭', '🥘', 'diet', 21, 1, 4, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (15, 0, '每日步行 8000 步', '👟', 'exercise', 30, 1, 5, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (16, 0, '早晨运动 30 分钟', '🏃', 'exercise', 30, 1, 6, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (17, 0, '睡前拉伸放松', '🤸', 'exercise', 21, 1, 7, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (18, 0, '每周力量训练 3 次', '💪', 'exercise', 30, 1, 8, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (19, 0, '23 点前入睡', '🌙', 'sleep', 30, 1, 9, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (20, 0, '早上 7 点前起床', '⏰', 'sleep', 21, 1, 10, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (21, 0, '睡前不玩手机', '📵', 'sleep', 21, 1, 11, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (22, 0, '冥想 10 分钟', '🧘', 'mental', 21, 1, 12, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (23, 0, '每日阅读 20 分钟', '📖', 'mental', 21, 1, 13, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (24, 0, '写日记或记录心情', '📝', 'mental', 30, 1, 14, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (25, 0, '戒烟 / 不吸烟', '🚭', 'other', 30, 1, 15, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (26, 0, '少喝酒', '🍵', 'other', 30, 1, 16, '2026-03-08 19:06:32');
INSERT INTO `habit` VALUES (38, 10, '冥想 10 分钟', '🧘', 'mental', 21, 1, 0, '2026-03-08 19:38:20');
INSERT INTO `habit` VALUES (39, 10, '每日阅读 20 分钟', '📖', 'mental', 21, 1, 4, '2026-03-08 19:38:20');
INSERT INTO `habit` VALUES (40, 10, '写日记或记录心情', '📝', 'mental', 30, 1, 1, '2026-03-08 19:38:20');
INSERT INTO `habit` VALUES (41, 10, '戒烟 / 不吸烟', '🚭', 'other', 30, 1, 6, '2026-03-08 19:38:20');
INSERT INTO `habit` VALUES (42, 10, '少喝酒', '🍵', 'other', 30, 1, 2, '2026-03-08 19:38:20');
INSERT INTO `habit` VALUES (43, 10, '而阿道夫', '⭐', 'other', 21, 1, 5, '2026-03-08 19:41:22');
INSERT INTO `habit` VALUES (48, 10, '不吃香菜', '✍️', 'other', 30, 1, 3, '2026-03-08 19:58:34');
INSERT INTO `habit` VALUES (88, 6, '按时吃早餐', '🍳', 'diet', 30, 1, 2, '2026-03-09 15:58:20');
INSERT INTO `habit` VALUES (89, 6, '不喝含糖饮料', '🚫', 'diet', 30, 1, 3, '2026-03-09 15:58:20');
INSERT INTO `habit` VALUES (90, 6, '减少外卖，自己做饭', '🥘', 'diet', 21, 1, 4, '2026-03-09 15:58:20');
INSERT INTO `habit` VALUES (91, 6, '每日步行 8000 步', '👟', 'exercise', 30, 1, 5, '2026-03-09 15:58:20');
INSERT INTO `habit` VALUES (92, 6, '早晨运动 30 分钟', '🏃', 'exercise', 30, 1, 6, '2026-03-09 15:58:20');
INSERT INTO `habit` VALUES (93, 6, '睡前拉伸放松', '🤸', 'exercise', 21, 1, 7, '2026-03-09 15:58:20');

-- ----------------------------
-- Table structure for habit_log
-- ----------------------------
DROP TABLE IF EXISTS `habit_log`;
CREATE TABLE `habit_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `habit_id` bigint NOT NULL COMMENT '习惯ID',
  `log_date` date NOT NULL COMMENT '打卡日期',
  `is_done` tinyint NOT NULL DEFAULT 1 COMMENT '是否完成：1-完成  0-未完成',
  `note` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '打卡备注',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uq_user_habit_date`(`user_id` ASC, `habit_id` ASC, `log_date` ASC) USING BTREE,
  INDEX `idx_user_date`(`user_id` ASC, `log_date` ASC) USING BTREE,
  INDEX `fk_log_habit`(`habit_id` ASC) USING BTREE,
  CONSTRAINT `fk_log_habit` FOREIGN KEY (`habit_id`) REFERENCES `habit` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_log_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 787 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '习惯打卡记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of habit_log
-- ----------------------------
INSERT INTO `habit_log` VALUES (37, 10, 39, '2026-03-08', 0, NULL, '2026-03-08 19:48:09');
INSERT INTO `habit_log` VALUES (39, 10, 48, '2026-03-08', 0, NULL, '2026-03-08 19:58:37');
INSERT INTO `habit_log` VALUES (40, 10, 43, '2026-03-08', 0, NULL, '2026-03-08 20:02:21');
INSERT INTO `habit_log` VALUES (781, 6, 89, '2026-03-09', 0, NULL, '2026-03-09 17:28:33');
INSERT INTO `habit_log` VALUES (782, 6, 88, '2026-03-09', 1, NULL, '2026-03-09 17:28:33');
INSERT INTO `habit_log` VALUES (783, 6, 91, '2026-03-09', 1, NULL, '2026-03-09 17:28:35');
INSERT INTO `habit_log` VALUES (784, 6, 90, '2026-03-09', 1, NULL, '2026-03-09 17:28:36');

-- ----------------------------
-- Table structure for health_profile
-- ----------------------------
DROP TABLE IF EXISTS `health_profile`;
CREATE TABLE `health_profile`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID（与 sys_user 1:1）',
  `birth_date` date NULL DEFAULT NULL COMMENT '出生日期',
  `gender` tinyint NOT NULL DEFAULT 0 COMMENT '性别：0-保密 1-男 2-女',
  `height` decimal(5, 1) NULL DEFAULT NULL COMMENT '身高 cm（用于BMI计算）',
  `activity_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'light' COMMENT '活动水平：sedentary / light / moderate / active',
  `health_goal` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'maintain' COMMENT '健康目标：lose_weight / maintain / gain_muscle / improve_fitness',
  `target_weight` decimal(5, 1) NULL DEFAULT NULL COMMENT '目标体重 kg',
  `health_score` tinyint NULL DEFAULT NULL COMMENT 'AI 综合健康评分（0-100）',
  `ai_assessment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'AI 综合评估报告',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uq_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_profile_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '健康档案表（静态基础信息）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of health_profile
-- ----------------------------
INSERT INTO `health_profile` VALUES (1, 2, '1998-05-15', 1, 175.0, 'light', 'lose_weight', 68.0, 82, NULL, '2026-03-04 23:47:13', '2026-03-04 23:47:13');
INSERT INTO `health_profile` VALUES (2, 6, '2002-08-20', 1, 172.0, 'light', 'maintain', 65.0, 70, '<!--BADGES:体重偏轻,运动待加强,饮食均衡--><strong style=\"color:#00e5a0\">综合结论：</strong>您的BMI处于正常范围，但体重偏轻，可能需要适当增加体重以保持健康。<br><br><strong style=\"color:#00e5a0\">BMI分析：</strong>BMI值为20.3，属于正常范围（18.5-23.9），但考虑到您的目标体重为65.0 kg，建议适当增加体重。<br><br><strong style=\"color:#00e5a0\">运动建议：</strong>您的活动水平为轻度，建议增加运动频率和强度，每周至少进行3次中等强度的有氧运动，以帮助增加体重。<br><br><strong style=\"color:#00e5a0\">饮食建议：</strong>增加蛋白质和健康脂肪的摄入，如鱼类、瘦肉、坚果和橄榄油，同时确保摄入足够的碳水化合物，以支持体重增加。<br><br><strong style=\"color:#f59e0b\">注意事项：</strong>关注体重变化，避免过度增重，保持均衡饮食和适量运动。', '2026-03-07 12:16:31', '2026-03-08 02:03:06');

-- ----------------------------
-- Table structure for sleep_record
-- ----------------------------
DROP TABLE IF EXISTS `sleep_record`;
CREATE TABLE `sleep_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `sleep_date` date NOT NULL COMMENT '入睡日期',
  `sleep_start` datetime NULL DEFAULT NULL COMMENT '入睡时间',
  `sleep_end` datetime NULL DEFAULT NULL COMMENT '起床时间',
  `duration_min` int NULL DEFAULT NULL COMMENT '睡眠时长 分钟（系统计算）',
  `quality` tinyint NOT NULL DEFAULT 3 COMMENT '睡眠质量：1-很差  2-差  3-一般  4-良好  5-很好',
  `wake_times` tinyint NULL DEFAULT 0 COMMENT '夜间醒来次数',
  `note` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `ai_suggestion` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'AI 睡眠分析与改善建议',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uq_user_date`(`user_id` ASC, `sleep_date` ASC) USING BTREE,
  INDEX `idx_user_date`(`user_id` ASC, `sleep_date` ASC) USING BTREE,
  CONSTRAINT `fk_sleep_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 105 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '睡眠记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sleep_record
-- ----------------------------
INSERT INTO `sleep_record` VALUES (1, 6, '2026-02-26', '2026-02-26 23:10:00', '2026-02-27 07:05:00', 475, 4, 0, NULL, NULL, '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (2, 6, '2026-02-27', '2026-02-27 23:30:00', '2026-02-28 06:30:00', 420, 3, 1, '中途醒来一次', NULL, '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (3, 6, '2026-02-28', '2026-02-28 22:50:00', '2026-03-01 07:10:00', 500, 5, 0, '睡得很好', NULL, '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (4, 6, '2026-03-01', '2026-03-01 23:00:00', '2026-03-02 07:00:00', 480, 4, 0, NULL, NULL, '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (5, 6, '2026-03-02', '2026-03-02 23:30:00', '2026-03-03 06:00:00', 390, 3, 2, '睡前玩手机', NULL, '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (6, 6, '2026-03-03', '2026-03-03 22:30:00', '2026-03-04 07:30:00', 540, 5, 0, '早睡效果好', NULL, '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (7, 6, '2026-03-04', '2026-03-04 23:15:00', '2026-03-05 07:30:00', 495, 4, 0, '好好好', NULL, '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (8, 6, '2026-03-05', '2026-03-05 23:30:00', '2026-03-06 07:30:00', 540, 5, 0, '666', NULL, '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (9, 6, '2026-03-06', '2026-03-06 23:10:00', '2026-03-07 07:30:00', 500, 4, 1, '牛牛牛', NULL, '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (12, 6, '2026-03-07', '2026-03-07 23:30:00', '2026-03-08 07:30:00', 480, 4, 0, '好玩', '<!DOCTYPE html><br><html><br><head><br>    <title>睡眠分析</title><br></head><br><body><br>    <p><strong style=\"color:#7c6af5\">标题</strong></p><br>    <p>近7天平均睡眠时长为<strong style=\"color:#00e5a0\">8.2小时</strong>，睡眠质量评分为<strong style=\"color:#00e5a0\">4.2/5</strong>。睡眠时长较为充足，但质量有所波动。</p><br>    · <span style=\"color:#f59e0b\">睡前玩手机</span>可能影响了睡眠质量，建议睡前至少1小时内避免使用电子设备。<br>    · 可以尝试调整睡眠时间，如将入睡时间提前至22:00，以提高睡眠质量。<br>    · 睡眠时长波动较大，建议保持稳定的作息时间，有助于改善睡眠质量。<br></body><br></html>', '2026-03-04 23:47:13');
INSERT INTO `sleep_record` VALUES (14, 6, '2026-03-08', '2026-03-08 23:15:00', '2026-03-09 07:40:00', 505, 4, 0, NULL, '<!DOCTYPE html><br><html><br><head><br>    <title>睡眠分析</title><br></head><br><body><br>    <p><strong style=\"color:#7c6af5\">睡眠分析</strong></p><br>    <p>近7天平均睡眠时长为：<strong style=\"color:#00e5a0\">8.5小时</strong>，睡眠质量评分为：<strong style=\"color:#00e5a0\">4.3/5</strong>。</p><br>    · 保持良好的作息规律，尽量在每晚同一时间入睡和起床。<br>    · 注意睡前避免咖啡因和电子屏幕，以改善睡眠质量。<br>    · 如果夜间醒来，尝试深呼吸或进行简单的放松练习，帮助快速入睡。<br>    · 注意睡眠环境，保持安静、黑暗和适宜的温度。<br>    <span style=\"color:#f59e0b\">注意：睡眠质量评分较低，可能需要进一步调整生活习惯。</span><br></body><br></html>', '2026-03-09 10:51:14');
INSERT INTO `sleep_record` VALUES (15, 6, '2026-03-10', '2026-03-09 22:41:00', '2026-03-10 06:50:00', 489, 4, 0, '好好好', NULL, '2026-03-10 08:00:00');
INSERT INTO `sleep_record` VALUES (16, 6, '2026-03-11', '2026-03-10 23:02:00', '2026-03-11 06:50:00', 468, 5, 0, '早醒了一次', NULL, '2026-03-11 08:00:00');
INSERT INTO `sleep_record` VALUES (17, 6, '2026-03-12', '2026-03-11 23:11:00', '2026-03-12 06:50:00', 459, 3, 1, '', NULL, '2026-03-12 08:00:00');
INSERT INTO `sleep_record` VALUES (18, 6, '2026-03-13', '2026-03-12 23:04:00', '2026-03-13 07:18:00', 494, 5, 0, '睡得很香', NULL, '2026-03-13 08:00:00');
INSERT INTO `sleep_record` VALUES (19, 6, '2026-03-14', '2026-03-13 23:45:00', '2026-03-14 07:48:00', 483, 3, 1, '', NULL, '2026-03-14 08:00:00');
INSERT INTO `sleep_record` VALUES (20, 6, '2026-03-15', '2026-03-14 23:25:00', '2026-03-15 07:34:00', 489, 4, 0, '', NULL, '2026-03-15 08:00:00');
INSERT INTO `sleep_record` VALUES (21, 6, '2026-03-16', '2026-03-15 23:00:00', '2026-03-16 06:47:00', 467, 5, 0, '早醒了一次', NULL, '2026-03-16 08:00:00');
INSERT INTO `sleep_record` VALUES (22, 6, '2026-03-17', '2026-03-16 22:53:00', '2026-03-17 06:39:00', 466, 4, 0, '睡前看手机', NULL, '2026-03-17 08:00:00');
INSERT INTO `sleep_record` VALUES (23, 6, '2026-03-18', '2026-03-17 22:49:00', '2026-03-18 06:51:00', 482, 5, 0, '好好好', NULL, '2026-03-18 08:00:00');
INSERT INTO `sleep_record` VALUES (24, 6, '2026-03-19', '2026-03-18 22:35:00', '2026-03-19 06:47:00', 492, 4, 0, '早醒了一次', NULL, '2026-03-19 08:00:00');
INSERT INTO `sleep_record` VALUES (25, 6, '2026-03-20', '2026-03-19 23:11:00', '2026-03-20 06:55:00', 464, 2, 3, '有点难入睡', NULL, '2026-03-20 08:00:00');
INSERT INTO `sleep_record` VALUES (26, 6, '2026-03-21', '2026-03-20 23:56:00', '2026-03-21 07:52:00', 476, 4, 0, '早醒了一次', NULL, '2026-03-21 08:00:00');
INSERT INTO `sleep_record` VALUES (27, 6, '2026-03-22', '2026-03-21 23:56:00', '2026-03-22 08:21:00', 505, 5, 0, '好好好', NULL, '2026-03-22 08:00:00');
INSERT INTO `sleep_record` VALUES (28, 6, '2026-03-23', '2026-03-22 23:26:00', '2026-03-23 06:43:00', 437, 4, 0, '有点难入睡', NULL, '2026-03-23 08:00:00');
INSERT INTO `sleep_record` VALUES (29, 6, '2026-03-24', '2026-03-23 22:27:00', '2026-03-24 07:29:00', 542, 4, 0, '', NULL, '2026-03-24 08:00:00');
INSERT INTO `sleep_record` VALUES (30, 6, '2026-03-25', '2026-03-24 22:21:00', '2026-03-25 06:47:00', 506, 4, 0, '睡前看手机', NULL, '2026-03-25 08:00:00');
INSERT INTO `sleep_record` VALUES (31, 6, '2026-03-26', '2026-03-25 22:36:00', '2026-03-26 06:51:00', 495, 4, 0, '睡得很香', NULL, '2026-03-26 08:00:00');
INSERT INTO `sleep_record` VALUES (32, 6, '2026-03-27', '2026-03-26 23:20:00', '2026-03-27 07:24:00', 484, 5, 0, '有点难入睡', NULL, '2026-03-27 08:00:00');
INSERT INTO `sleep_record` VALUES (33, 6, '2026-03-28', '2026-03-27 22:31:00', '2026-03-28 07:04:00', 513, 5, 0, '', NULL, '2026-03-28 08:00:00');
INSERT INTO `sleep_record` VALUES (34, 6, '2026-03-29', '2026-03-28 23:54:00', '2026-03-29 07:34:00', 460, 4, 0, '', NULL, '2026-03-29 08:00:00');
INSERT INTO `sleep_record` VALUES (35, 6, '2026-03-30', '2026-03-29 23:18:00', '2026-03-30 07:02:00', 464, 3, 1, '', NULL, '2026-03-30 08:00:00');
INSERT INTO `sleep_record` VALUES (36, 6, '2026-03-31', '2026-03-30 22:44:00', '2026-03-31 07:04:00', 500, 5, 0, '', NULL, '2026-03-31 08:00:00');
INSERT INTO `sleep_record` VALUES (37, 6, '2026-04-01', '2026-03-31 22:39:00', '2026-04-01 06:51:00', 492, 5, 0, '早醒了一次', NULL, '2026-04-01 08:00:00');
INSERT INTO `sleep_record` VALUES (38, 6, '2026-04-02', '2026-04-01 22:46:00', '2026-04-02 07:08:00', 502, 4, 0, '睡前看手机', NULL, '2026-04-02 08:00:00');
INSERT INTO `sleep_record` VALUES (39, 6, '2026-04-03', '2026-04-02 22:30:00', '2026-04-03 07:06:00', 516, 4, 0, '好好好', NULL, '2026-04-03 08:00:00');
INSERT INTO `sleep_record` VALUES (40, 6, '2026-04-04', '2026-04-03 23:57:00', '2026-04-04 08:15:00', 498, 4, 0, '', NULL, '2026-04-04 08:00:00');
INSERT INTO `sleep_record` VALUES (41, 6, '2026-04-05', '2026-04-04 22:33:00', '2026-04-05 07:34:00', 541, 5, 0, '', NULL, '2026-04-05 08:00:00');
INSERT INTO `sleep_record` VALUES (42, 6, '2026-04-06', '2026-04-05 22:43:00', '2026-04-06 07:05:00', 502, 5, 0, '', NULL, '2026-04-06 08:00:00');
INSERT INTO `sleep_record` VALUES (43, 6, '2026-04-07', '2026-04-06 23:20:00', '2026-04-07 07:12:00', 472, 4, 0, '有点难入睡', NULL, '2026-04-07 08:00:00');
INSERT INTO `sleep_record` VALUES (44, 6, '2026-04-08', '2026-04-07 23:04:00', '2026-04-08 06:50:00', 466, 4, 0, '睡前看手机', NULL, '2026-04-08 08:00:00');
INSERT INTO `sleep_record` VALUES (45, 6, '2026-04-09', '2026-04-08 23:22:00', '2026-04-09 07:26:00', 484, 4, 0, '睡前看手机', NULL, '2026-04-09 08:00:00');
INSERT INTO `sleep_record` VALUES (46, 6, '2026-04-10', '2026-04-09 22:24:00', '2026-04-10 07:11:00', 527, 4, 0, '', NULL, '2026-04-10 08:00:00');
INSERT INTO `sleep_record` VALUES (47, 6, '2026-04-11', '2026-04-10 23:31:00', '2026-04-11 07:46:00', 495, 3, 1, '', NULL, '2026-04-11 08:00:00');
INSERT INTO `sleep_record` VALUES (48, 6, '2026-04-12', '2026-04-11 23:17:00', '2026-04-12 07:35:00', 498, 4, 0, '睡得很香', NULL, '2026-04-12 08:00:00');
INSERT INTO `sleep_record` VALUES (49, 6, '2026-04-13', '2026-04-12 22:58:00', '2026-04-13 06:43:00', 465, 4, 0, '睡得很香', NULL, '2026-04-13 08:00:00');
INSERT INTO `sleep_record` VALUES (50, 6, '2026-04-14', '2026-04-13 22:28:00', '2026-04-14 07:16:00', 528, 4, 0, '好好好', NULL, '2026-04-14 08:00:00');
INSERT INTO `sleep_record` VALUES (51, 6, '2026-04-15', '2026-04-14 23:28:00', '2026-04-15 07:19:00', 471, 5, 0, '早醒了一次', NULL, '2026-04-15 08:00:00');
INSERT INTO `sleep_record` VALUES (52, 6, '2026-04-16', '2026-04-15 22:31:00', '2026-04-16 07:24:00', 533, 4, 0, '好好好', NULL, '2026-04-16 08:00:00');
INSERT INTO `sleep_record` VALUES (53, 6, '2026-04-17', '2026-04-16 23:01:00', '2026-04-17 07:01:00', 480, 4, 0, '有点难入睡', NULL, '2026-04-17 08:00:00');
INSERT INTO `sleep_record` VALUES (54, 6, '2026-04-18', '2026-04-17 23:16:00', '2026-04-18 07:23:00', 487, 2, 3, '', NULL, '2026-04-18 08:00:00');
INSERT INTO `sleep_record` VALUES (55, 6, '2026-04-19', '2026-04-18 23:02:00', '2026-04-19 08:07:00', 545, 4, 0, '睡得很香', NULL, '2026-04-19 08:00:00');
INSERT INTO `sleep_record` VALUES (56, 6, '2026-04-20', '2026-04-19 22:33:00', '2026-04-20 07:29:00', 536, 4, 0, '', NULL, '2026-04-20 08:00:00');
INSERT INTO `sleep_record` VALUES (57, 6, '2026-04-21', '2026-04-20 22:23:00', '2026-04-21 06:59:00', 516, 3, 1, '好好好', NULL, '2026-04-21 08:00:00');
INSERT INTO `sleep_record` VALUES (58, 6, '2026-04-22', '2026-04-21 23:27:00', '2026-04-22 06:38:00', 431, 4, 0, '睡前看手机', NULL, '2026-04-22 08:00:00');
INSERT INTO `sleep_record` VALUES (59, 6, '2026-04-23', '2026-04-22 23:22:00', '2026-04-23 06:38:00', 436, 4, 0, '有点难入睡', NULL, '2026-04-23 08:00:00');
INSERT INTO `sleep_record` VALUES (60, 6, '2026-04-24', '2026-04-23 23:06:00', '2026-04-24 07:11:00', 485, 4, 0, '好好好', NULL, '2026-04-24 08:00:00');
INSERT INTO `sleep_record` VALUES (61, 6, '2026-04-25', '2026-04-24 22:54:00', '2026-04-25 07:19:00', 505, 4, 0, '', NULL, '2026-04-25 08:00:00');
INSERT INTO `sleep_record` VALUES (62, 6, '2026-04-26', '2026-04-25 22:48:00', '2026-04-26 07:16:00', 508, 5, 0, '', NULL, '2026-04-26 08:00:00');
INSERT INTO `sleep_record` VALUES (63, 6, '2026-04-27', '2026-04-26 22:24:00', '2026-04-27 06:47:00', 503, 5, 0, '', NULL, '2026-04-27 08:00:00');
INSERT INTO `sleep_record` VALUES (64, 6, '2026-04-28', '2026-04-27 22:37:00', '2026-04-28 06:47:00', 490, 5, 0, '有点难入睡', NULL, '2026-04-28 08:00:00');
INSERT INTO `sleep_record` VALUES (65, 6, '2026-04-29', '2026-04-28 22:36:00', '2026-04-29 06:59:00', 503, 3, 0, '', NULL, '2026-04-29 08:00:00');
INSERT INTO `sleep_record` VALUES (66, 6, '2026-04-30', '2026-04-29 22:39:00', '2026-04-30 06:56:00', 497, 4, 0, '早醒了一次', NULL, '2026-04-30 08:00:00');
INSERT INTO `sleep_record` VALUES (67, 6, '2026-05-01', '2026-04-30 23:29:00', '2026-05-01 06:31:00', 422, 4, 0, '好好好', NULL, '2026-05-01 08:00:00');
INSERT INTO `sleep_record` VALUES (68, 6, '2026-05-02', '2026-05-01 23:16:00', '2026-05-02 08:09:00', 533, 3, 1, '', NULL, '2026-05-02 08:00:00');
INSERT INTO `sleep_record` VALUES (69, 6, '2026-05-03', '2026-05-02 23:11:00', '2026-05-03 07:18:00', 487, 4, 0, '', NULL, '2026-05-03 08:00:00');
INSERT INTO `sleep_record` VALUES (70, 6, '2026-05-04', '2026-05-03 23:20:00', '2026-05-04 06:30:00', 430, 2, 2, '睡前看手机', NULL, '2026-05-04 08:00:00');
INSERT INTO `sleep_record` VALUES (71, 6, '2026-05-05', '2026-05-04 23:02:00', '2026-05-05 07:18:00', 496, 2, 3, '', NULL, '2026-05-05 08:00:00');
INSERT INTO `sleep_record` VALUES (72, 6, '2026-05-06', '2026-05-05 22:31:00', '2026-05-06 06:57:00', 506, 4, 0, '', NULL, '2026-05-06 08:00:00');
INSERT INTO `sleep_record` VALUES (73, 6, '2026-05-07', '2026-05-06 22:41:00', '2026-05-07 06:45:00', 484, 3, 1, '', NULL, '2026-05-07 08:00:00');
INSERT INTO `sleep_record` VALUES (74, 6, '2026-05-08', '2026-05-07 23:07:00', '2026-05-08 06:40:00', 453, 4, 0, '睡得很香', NULL, '2026-05-08 08:00:00');
INSERT INTO `sleep_record` VALUES (75, 6, '2026-05-09', '2026-05-08 23:24:00', '2026-05-09 07:58:00', 514, 5, 0, '', NULL, '2026-05-09 08:00:00');
INSERT INTO `sleep_record` VALUES (76, 6, '2026-05-10', '2026-05-09 23:09:00', '2026-05-10 08:20:00', 551, 5, 0, '好好好', NULL, '2026-05-10 08:00:00');
INSERT INTO `sleep_record` VALUES (77, 6, '2026-05-11', '2026-05-10 23:21:00', '2026-05-11 06:35:00', 434, 5, 0, '', NULL, '2026-05-11 08:00:00');
INSERT INTO `sleep_record` VALUES (78, 6, '2026-05-12', '2026-05-11 22:45:00', '2026-05-12 06:37:00', 472, 5, 0, '有点难入睡', NULL, '2026-05-12 08:00:00');
INSERT INTO `sleep_record` VALUES (79, 6, '2026-05-13', '2026-05-12 22:40:00', '2026-05-13 06:37:00', 477, 3, 1, '', NULL, '2026-05-13 08:00:00');
INSERT INTO `sleep_record` VALUES (80, 6, '2026-05-14', '2026-05-13 23:14:00', '2026-05-14 06:31:00', 437, 4, 0, '', NULL, '2026-05-14 08:00:00');
INSERT INTO `sleep_record` VALUES (81, 6, '2026-05-15', '2026-05-14 22:54:00', '2026-05-15 06:48:00', 474, 5, 0, '睡得很香', NULL, '2026-05-15 08:00:00');
INSERT INTO `sleep_record` VALUES (82, 6, '2026-05-16', '2026-05-15 22:31:00', '2026-05-16 08:01:00', 570, 4, 0, '睡前看手机', NULL, '2026-05-16 08:00:00');
INSERT INTO `sleep_record` VALUES (83, 6, '2026-05-17', '2026-05-16 23:15:00', '2026-05-17 08:02:00', 527, 5, 0, '', NULL, '2026-05-17 08:00:00');
INSERT INTO `sleep_record` VALUES (84, 6, '2026-05-18', '2026-05-17 22:38:00', '2026-05-18 07:05:00', 507, 3, 1, '早醒了一次', NULL, '2026-05-18 08:00:00');
INSERT INTO `sleep_record` VALUES (85, 6, '2026-05-19', '2026-05-18 23:08:00', '2026-05-19 07:08:00', 480, 4, 0, '', NULL, '2026-05-19 08:00:00');
INSERT INTO `sleep_record` VALUES (86, 6, '2026-05-20', '2026-05-19 23:01:00', '2026-05-20 07:18:00', 497, 3, 0, '早醒了一次', NULL, '2026-05-20 08:00:00');
INSERT INTO `sleep_record` VALUES (87, 6, '2026-05-21', '2026-05-20 23:19:00', '2026-05-21 06:52:00', 453, 4, 0, '好好好', NULL, '2026-05-21 08:00:00');
INSERT INTO `sleep_record` VALUES (88, 6, '2026-05-22', '2026-05-21 23:27:00', '2026-05-22 07:30:00', 483, 3, 1, '睡前看手机', NULL, '2026-05-22 08:00:00');
INSERT INTO `sleep_record` VALUES (89, 6, '2026-05-23', '2026-05-22 22:34:00', '2026-05-23 07:10:00', 516, 4, 0, '', NULL, '2026-05-23 08:00:00');
INSERT INTO `sleep_record` VALUES (90, 6, '2026-05-24', '2026-05-23 23:37:00', '2026-05-24 07:57:00', 500, 4, 0, '睡得很香', NULL, '2026-05-24 08:00:00');
INSERT INTO `sleep_record` VALUES (91, 6, '2026-05-25', '2026-05-24 23:18:00', '2026-05-25 07:09:00', 471, 4, 0, '', NULL, '2026-05-25 08:00:00');
INSERT INTO `sleep_record` VALUES (92, 6, '2026-05-26', '2026-05-25 22:39:00', '2026-05-26 07:27:00', 528, 4, 0, '', NULL, '2026-05-26 08:00:00');
INSERT INTO `sleep_record` VALUES (93, 6, '2026-05-27', '2026-05-26 22:33:00', '2026-05-27 06:55:00', 502, 3, 1, '', NULL, '2026-05-27 08:00:00');
INSERT INTO `sleep_record` VALUES (94, 6, '2026-05-28', '2026-05-27 22:25:00', '2026-05-28 07:17:00', 532, 5, 0, '好好好', NULL, '2026-05-28 08:00:00');
INSERT INTO `sleep_record` VALUES (95, 6, '2026-05-29', '2026-05-28 22:35:00', '2026-05-29 07:16:00', 521, 5, 0, '有点难入睡', NULL, '2026-05-29 08:00:00');
INSERT INTO `sleep_record` VALUES (96, 6, '2026-05-30', '2026-05-29 22:49:00', '2026-05-30 07:39:00', 530, 5, 0, '', NULL, '2026-05-30 08:00:00');
INSERT INTO `sleep_record` VALUES (97, 6, '2026-05-31', '2026-05-30 23:11:00', '2026-05-31 07:59:00', 528, 4, 0, '睡得很香', NULL, '2026-05-31 08:00:00');
INSERT INTO `sleep_record` VALUES (98, 6, '2026-06-01', '2026-05-31 22:50:00', '2026-06-01 07:02:00', 492, 5, 0, '有点难入睡', NULL, '2026-06-01 08:00:00');
INSERT INTO `sleep_record` VALUES (99, 6, '2026-06-02', '2026-06-01 23:13:00', '2026-06-02 06:32:00', 439, 4, 0, '', NULL, '2026-06-02 08:00:00');
INSERT INTO `sleep_record` VALUES (100, 6, '2026-06-03', '2026-06-02 23:16:00', '2026-06-03 06:42:00', 446, 5, 0, '早醒了一次', NULL, '2026-06-03 08:00:00');
INSERT INTO `sleep_record` VALUES (101, 6, '2026-06-04', '2026-06-03 23:08:00', '2026-06-04 07:00:00', 472, 4, 0, '早醒了一次', NULL, '2026-06-04 08:00:00');
INSERT INTO `sleep_record` VALUES (102, 6, '2026-06-05', '2026-06-04 22:47:00', '2026-06-05 06:54:00', 487, 5, 0, '好好好', NULL, '2026-06-05 08:00:00');
INSERT INTO `sleep_record` VALUES (103, 6, '2026-06-06', '2026-06-05 23:29:00', '2026-06-06 07:17:00', 468, 4, 0, '好好好', NULL, '2026-06-06 08:00:00');
INSERT INTO `sleep_record` VALUES (104, 6, '2026-06-07', '2026-06-06 23:10:00', '2026-06-07 07:34:00', 504, 5, 0, '', NULL, '2026-06-07 08:00:00');

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置键（唯一）',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置值',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '配置说明',
  `updated_by` bigint NULL DEFAULT NULL COMMENT '最后修改人（管理员ID）',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uq_config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'ai_prompt_diet', '你是专业营养师助手。用户信息：身高{height}cm，体重{weight}kg，BMI {bmi}，健康目标：{goal}，活动水平：{activity}。请根据用户今日饮食记录（总热量{calories}kcal，蛋白质{protein}g，碳水{carb}g，脂肪{fat}g），给出简洁的个性化饮食改善建议，控制在150字以内。', '饮食管理模块 AI Prompt 模板', NULL, '2026-03-04 23:47:12');
INSERT INTO `sys_config` VALUES (2, 'ai_prompt_exercise', '你是专业运动健身教练。用户信息：体重{weight}kg，健康目标：{goal}，活动水平：{activity}。请根据用户近期运动数据（本周累计运动{duration}分钟，消耗{calories}kcal），生成下周个性化运动计划建议，包含运动类型、频次和时长，控制在200字以内。', '运动管理模块 AI Prompt 模板', NULL, '2026-03-04 23:47:12');
INSERT INTO `sys_config` VALUES (3, 'ai_prompt_sleep', '你是睡眠健康专家。用户近7天睡眠数据：平均时长{avg_hours}小时，平均质量评分{avg_quality}/5，平均夜醒{avg_wake}次。请分析睡眠状况并给出针对性改善建议，控制在100字以内。', '睡眠管理模块 AI Prompt 模板', 1, '2026-03-09 14:43:26');
INSERT INTO `sys_config` VALUES (4, 'ai_prompt_assess', '你是综合健康顾问。用户档案：{age}岁，{gender}，身高{height}cm，体重{weight}kg，BMI {bmi}，健康目标：{goal}。请从体重、运动、睡眠、饮食四个维度进行综合健康评估，给出0-100的综合评分及简要说明，控制在250字以内。', '健康评估模块 AI Prompt 模板', NULL, '2026-03-04 23:47:12');
INSERT INTO `sys_config` VALUES (5, 'system_version', '1.0.1', '系统版本号', 1, '2026-03-09 14:57:11');
INSERT INTO `sys_config` VALUES (6, 'habit_preset_max', '7', '系统预设习惯最大数量', 1, '2026-03-09 18:38:21');
INSERT INTO `sys_config` VALUES (7, 'ai_daily_limit', '10', '普通用户——健康问答每日 AI 调用次数上限', 1, '2026-03-09 18:51:53');

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NULL DEFAULT NULL COMMENT '操作用户ID（可为空）',
  `log_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '日志类型：login_fail / api_call / operation',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '日志内容描述',
  `ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作 IP',
  `uri` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '请求路径',
  `cost_ms` int NULL DEFAULT NULL COMMENT '接口耗时 ms',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '结果：1-成功  0-失败',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_log_type`(`log_type` ASC) USING BTREE,
  INDEX `idx_created`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 573 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------
INSERT INTO `sys_log` VALUES (1, NULL, 'login_fail', '用户名 hacker 登录失败，密码错误', '192.168.1.100', '/api/auth/login', 45, 0, '2026-03-04 23:47:13');
INSERT INTO `sys_log` VALUES (2, 2, 'login_fail', '用户 demo 连续登录失败第3次', '10.0.0.25', '/api/auth/login', 38, 0, '2026-03-04 23:47:13');
INSERT INTO `sys_log` VALUES (3, 2, 'operation', '用户 demo 更新健康档案', '10.0.0.25', '/api/profile/update', 120, 1, '2026-03-04 23:47:13');
INSERT INTO `sys_log` VALUES (4, 3, 'api_call', '调用 AI 饮食建议接口，消耗 Token: 856', '10.0.0.31', '/api/ai/diet-advice', 2340, 1, '2026-03-04 23:47:13');
INSERT INTO `sys_log` VALUES (5, 3, 'api_call', '调用 AI 综合评估接口，消耗 Token: 1203', '10.0.0.31', '/api/ai/assessment', 3100, 1, '2026-03-04 23:47:13');
INSERT INTO `sys_log` VALUES (6, 3, 'operation', '用户 liangyh 新增饮食记录', '10.0.0.31', '/api/diet/add', 89, 1, '2026-03-04 23:47:13');
INSERT INTO `sys_log` VALUES (569, 1, 'api_call', 'API调用：AdminController.clearTodayLogs()', '0:0:0:0:0:0:0:1', '/api/v1/admin/logs/today', 312, 1, '2026-03-09 19:10:33');
INSERT INTO `sys_log` VALUES (570, 1, 'api_call', 'API调用：AdminController.getLogs(..)', '0:0:0:0:0:0:0:1', '/api/v1/admin/logs', 3, 1, '2026-03-09 19:10:33');
INSERT INTO `sys_log` VALUES (571, 1, 'api_call', 'API调用：AdminController.getLogs(..)', '0:0:0:0:0:0:0:1', '/api/v1/admin/logs', 5, 1, '2026-03-09 19:10:37');
INSERT INTO `sys_log` VALUES (572, 1, 'api_call', 'API调用：AdminController.getMonitor()', '0:0:0:0:0:0:0:1', '/api/v1/admin/monitor', 142, 1, '2026-03-09 19:10:37');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID（主键）',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录用户名（唯一）',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'BCrypt 加密密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱（唯一）',
  `role` tinyint NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户  1-管理员',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-正常  0-禁用',
  `login_fail_count` int NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
  `lock_until` datetime NULL DEFAULT NULL COMMENT '账号锁定截止时间',
  `last_login_at` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uq_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uq_email`(`email` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户账号表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$dU9CacHiGtdn5nJcfpzUletytbrFzW0zQD8wpPKKTmIE/ykYF.1h.', '系统管理员', 'admin@health.com', 1, 1, 0, NULL, '2026-03-09 18:59:12', NULL, '2026-03-04 23:47:13', '2026-03-09 14:14:39');
INSERT INTO `sys_user` VALUES (2, 'demo', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lN8K', 'Demo 用户', 'demo@health.com', 0, 1, 0, NULL, NULL, NULL, '2026-03-04 23:47:13', '2026-03-04 23:47:13');
INSERT INTO `sys_user` VALUES (3, 'liangyh', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lN8K', '一恒', 'liangyh@health.com', 0, 1, 0, NULL, NULL, NULL, '2026-03-04 23:47:13', '2026-03-05 21:18:13');
INSERT INTO `sys_user` VALUES (4, 'user', '$2a$10$CmB/TK8u0QmM.RXfSoXOaOkAwrMRyHZCDPNMiG5bM96x8.M7pdaj2', '牛牛', '2958619262@qq.com', 1, 1, 0, NULL, '2026-03-09 14:40:38', '0:0:0:0:0:0:0:1', '2026-03-05 21:11:01', '2026-03-09 14:42:01');
INSERT INTO `sys_user` VALUES (6, 'yiheng', '$2a$10$dU9CacHiGtdn5nJcfpzUletytbrFzW0zQD8wpPKKTmIE/ykYF.1h.', 'Brave', 'yesyiheng@gmail.com', 0, 1, 0, NULL, '2026-03-09 19:00:19', '0:0:0:0:0:0:0:1', '2026-03-05 22:12:05', '2026-03-09 19:00:11');
INSERT INTO `sys_user` VALUES (7, 'liang', '$2a$10$Q6AI3KDKYocKbRrwruODve3DzKMcH95pTxp9U5SCNwqHGvdA5xqLS', '牛牛', '12345678@qq.com', 0, 0, 0, NULL, '2026-03-06 00:21:53', '0:0:0:0:0:0:0:1', '2026-03-06 00:20:42', '2026-03-09 14:42:05');
INSERT INTO `sys_user` VALUES (9, 'niuniu', '$2a$10$2cGypMijeo8wass15jcK9.Yt6aRtttdwuVW8p80Nh4.EG46Qx9T6m', '牛牛', '123456789@qq.com', 0, 1, 0, NULL, NULL, NULL, '2026-03-06 13:46:29', '2026-03-09 19:10:20');
INSERT INTO `sys_user` VALUES (10, 'lyh', '$2a$10$okXPMqFPZ3IXhRT1QyY89OCX6oZPhZvEzoI4IC1HKRtcv31OfLEhK', '牛', '3191344334@qq.com', 0, 1, 1, NULL, '2026-03-09 16:06:39', NULL, '2026-03-08 19:38:20', '2026-03-09 16:06:55');

-- ----------------------------
-- Table structure for weight_log
-- ----------------------------
DROP TABLE IF EXISTS `weight_log`;
CREATE TABLE `weight_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `log_date` date NOT NULL COMMENT '记录日期',
  `weight` decimal(5, 1) NOT NULL COMMENT '体重 kg',
  `bmi` decimal(4, 1) NULL DEFAULT NULL COMMENT 'BMI（后端根据 health_profile.height 自动计算）',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uq_user_date`(`user_id` ASC, `log_date` ASC) USING BTREE,
  INDEX `idx_user_date`(`user_id` ASC, `log_date` ASC) USING BTREE,
  CONSTRAINT `fk_wlog_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 46 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '体重历史日志表（趋势图数据源）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of weight_log
-- ----------------------------
INSERT INTO `weight_log` VALUES (1, 6, '2026-02-06', 69.8, 23.6, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (2, 6, '2026-02-09', 69.6, 23.5, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (3, 6, '2026-02-12', 69.4, 23.5, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (4, 6, '2026-02-15', 69.2, 23.4, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (5, 6, '2026-02-18', 69.0, 23.3, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (6, 6, '2026-02-21', 68.8, 23.2, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (7, 6, '2026-02-24', 68.6, 23.2, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (8, 6, '2026-02-27', 68.5, 23.1, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (9, 6, '2026-03-02', 68.3, 23.1, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (10, 6, '2026-03-05', 68.2, 23.0, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (11, 6, '2026-03-07', 62.0, 21.0, '2026-03-07 18:20:30', '2026-03-07 23:24:35');
INSERT INTO `weight_log` VALUES (12, 2, '2026-02-21', 73.0, 23.8, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (13, 2, '2026-02-28', 72.5, 23.7, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (14, 2, '2026-03-07', 72.0, 23.5, '2026-03-07 18:20:30', '2026-03-07 18:20:30');
INSERT INTO `weight_log` VALUES (15, 6, '2026-03-08', 60.0, 20.3, '2026-03-08 00:32:13', '2026-03-08 01:03:01');
INSERT INTO `weight_log` VALUES (16, 6, '2026-03-10', 60.2, 20.3, '2026-03-10 07:30:00', '2026-03-10 07:30:00');
INSERT INTO `weight_log` VALUES (17, 6, '2026-03-13', 60.2, 20.3, '2026-03-13 07:30:00', '2026-03-13 07:30:00');
INSERT INTO `weight_log` VALUES (18, 6, '2026-03-16', 60.3, 20.4, '2026-03-16 07:30:00', '2026-03-16 07:30:00');
INSERT INTO `weight_log` VALUES (19, 6, '2026-03-19', 60.4, 20.4, '2026-03-19 07:30:00', '2026-03-19 07:30:00');
INSERT INTO `weight_log` VALUES (20, 6, '2026-03-22', 60.6, 20.5, '2026-03-22 07:30:00', '2026-03-22 07:30:00');
INSERT INTO `weight_log` VALUES (21, 6, '2026-03-25', 60.5, 20.5, '2026-03-25 07:30:00', '2026-03-25 07:30:00');
INSERT INTO `weight_log` VALUES (22, 6, '2026-03-28', 60.7, 20.5, '2026-03-28 07:30:00', '2026-03-28 07:30:00');
INSERT INTO `weight_log` VALUES (23, 6, '2026-03-31', 60.9, 20.6, '2026-03-31 07:30:00', '2026-03-31 07:30:00');
INSERT INTO `weight_log` VALUES (24, 6, '2026-04-03', 61.1, 20.7, '2026-04-03 07:30:00', '2026-04-03 07:30:00');
INSERT INTO `weight_log` VALUES (25, 6, '2026-04-06', 61.3, 20.7, '2026-04-06 07:30:00', '2026-04-06 07:30:00');
INSERT INTO `weight_log` VALUES (26, 6, '2026-04-09', 61.5, 20.8, '2026-04-09 07:30:00', '2026-04-09 07:30:00');
INSERT INTO `weight_log` VALUES (27, 6, '2026-04-12', 61.7, 20.9, '2026-04-12 07:30:00', '2026-04-12 07:30:00');
INSERT INTO `weight_log` VALUES (28, 6, '2026-04-15', 61.8, 20.9, '2026-04-15 07:30:00', '2026-04-15 07:30:00');
INSERT INTO `weight_log` VALUES (29, 6, '2026-04-18', 61.8, 20.9, '2026-04-18 07:30:00', '2026-04-18 07:30:00');
INSERT INTO `weight_log` VALUES (30, 6, '2026-04-21', 62.0, 21.0, '2026-04-21 07:30:00', '2026-04-21 07:30:00');
INSERT INTO `weight_log` VALUES (31, 6, '2026-04-24', 62.0, 21.0, '2026-04-24 07:30:00', '2026-04-24 07:30:00');
INSERT INTO `weight_log` VALUES (32, 6, '2026-04-27', 62.2, 21.0, '2026-04-27 07:30:00', '2026-04-27 07:30:00');
INSERT INTO `weight_log` VALUES (33, 6, '2026-04-30', 62.2, 21.0, '2026-04-30 07:30:00', '2026-04-30 07:30:00');
INSERT INTO `weight_log` VALUES (34, 6, '2026-05-03', 62.1, 21.0, '2026-05-03 07:30:00', '2026-05-03 07:30:00');
INSERT INTO `weight_log` VALUES (35, 6, '2026-05-06', 62.1, 21.0, '2026-05-06 07:30:00', '2026-05-06 07:30:00');
INSERT INTO `weight_log` VALUES (36, 6, '2026-05-09', 62.3, 21.1, '2026-05-09 07:30:00', '2026-05-09 07:30:00');
INSERT INTO `weight_log` VALUES (37, 6, '2026-05-12', 62.3, 21.1, '2026-05-12 07:30:00', '2026-05-12 07:30:00');
INSERT INTO `weight_log` VALUES (38, 6, '2026-05-15', 62.3, 21.1, '2026-05-15 07:30:00', '2026-05-15 07:30:00');
INSERT INTO `weight_log` VALUES (39, 6, '2026-05-18', 62.2, 21.0, '2026-05-18 07:30:00', '2026-05-18 07:30:00');
INSERT INTO `weight_log` VALUES (40, 6, '2026-05-21', 62.4, 21.1, '2026-05-21 07:30:00', '2026-05-21 07:30:00');
INSERT INTO `weight_log` VALUES (41, 6, '2026-05-24', 62.3, 21.1, '2026-05-24 07:30:00', '2026-05-24 07:30:00');
INSERT INTO `weight_log` VALUES (42, 6, '2026-05-27', 62.5, 21.1, '2026-05-27 07:30:00', '2026-05-27 07:30:00');
INSERT INTO `weight_log` VALUES (43, 6, '2026-05-30', 62.6, 21.2, '2026-05-30 07:30:00', '2026-05-30 07:30:00');
INSERT INTO `weight_log` VALUES (44, 6, '2026-06-02', 62.7, 21.2, '2026-06-02 07:30:00', '2026-06-02 07:30:00');
INSERT INTO `weight_log` VALUES (45, 6, '2026-06-05', 62.6, 21.2, '2026-06-05 07:30:00', '2026-06-05 07:30:00');

SET FOREIGN_KEY_CHECKS = 1;
