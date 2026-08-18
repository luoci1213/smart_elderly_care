import pymysql

conn = pymysql.connect(host='127.0.0.1', port=3306, user='root', password='123456',
                       database='smart_elderly_care', charset='utf8mb4')
cur = conn.cursor()

# 1. Create caregiver_task table
cur.execute("""
CREATE TABLE IF NOT EXISTS caregiver_task (
  task_id INT AUTO_INCREMENT PRIMARY KEY,
  elderly_id BIGINT NOT NULL COMMENT '老人ID',
  task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
  task_type VARCHAR(30) DEFAULT 'DAILY' COMMENT '任务类型',
  assignee_id BIGINT DEFAULT NULL COMMENT '负责人ID(护工)',
  assignee_name VARCHAR(50) DEFAULT NULL COMMENT '负责人姓名',
  creator_id BIGINT DEFAULT NULL COMMENT '创建人ID',
  creator_name VARCHAR(50) DEFAULT NULL COMMENT '创建人姓名',
  status VARCHAR(20) DEFAULT 'IN_PROGRESS' COMMENT '状态: IN_PROGRESS/COMPLETED/OVERDUE/ABNORMAL',
  priority VARCHAR(20) DEFAULT 'NORMAL' COMMENT '优先级',
  scheduled_date DATE DEFAULT NULL COMMENT '计划日期',
  start_time VARCHAR(10) DEFAULT NULL COMMENT '开始时间',
  end_time VARCHAR(10) DEFAULT NULL COMMENT '结束时间',
  description TEXT DEFAULT NULL COMMENT '任务描述',
  completed_at DATETIME DEFAULT NULL COMMENT '完成时间',
  complete_remark VARCHAR(500) DEFAULT NULL COMMENT '完成备注',
  reward_points INT DEFAULT 0 COMMENT '奖励积分',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_elderly (elderly_id),
  INDEX idx_assignee (assignee_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='护工照护任务表'
""")
print('caregiver_task OK')

# 2. Create caregiver_task_item table
cur.execute("""
CREATE TABLE IF NOT EXISTS caregiver_task_item (
  item_id INT AUTO_INCREMENT PRIMARY KEY,
  task_id INT NOT NULL COMMENT '所属任务ID',
  item_name VARCHAR(100) NOT NULL COMMENT '子项名称',
  item_order INT DEFAULT 0 COMMENT '排序',
  is_completed TINYINT DEFAULT 0 COMMENT '是否完成 0/1',
  completed_at DATETIME DEFAULT NULL COMMENT '完成时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_task (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='护工任务待办事项表'
""")
print('caregiver_task_item OK')

# 3. Create caregiver_task_log table
cur.execute("""
CREATE TABLE IF NOT EXISTS caregiver_task_log (
  log_id INT AUTO_INCREMENT PRIMARY KEY,
  task_id INT NOT NULL COMMENT '任务ID',
  action_type VARCHAR(50) DEFAULT 'LOG' COMMENT '操作类型',
  content VARCHAR(500) DEFAULT NULL COMMENT '日志内容',
  operator_name VARCHAR(50) DEFAULT NULL COMMENT '操作人',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_task (task_id),
  INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='护工任务日志表'
""")
print('caregiver_task_log OK')

conn.commit()

# === Fill demo data matching screenshots ===
# Screenshot shows: 张国峰(501-02, 中度护理), 丽丽(501-02, 轻度护理), 汪峰(501-02, 重度护理)
# Tasks per elderly: 晨起(IN_PROGRESS), 辅助吃药(COMPLETED), 协助用餐(OVERDUE), 辅助洗澡(ABNORMAL)

tasks_data = [
    # 张国峰 elderly_id=1 的任务
    (1, 1, '晨起', 'DAILY', 8, '张海迪', 5, '李峰', 'IN_PROGRESS', 'HIGH', '2020-08-08', '08:00', '08:30', '请按照要求辅助老人晨起', None, None, 100),
    (2, 1, '辅助吃药', 'MEDICATION', 8, '张三', 5, '李峰', 'COMPLETED', 'HIGH', '2020-08-08', '08:00', '08:30', None, '2020-08-08 08:35:00', '已按时服药', 50),
    (3, 1, '协助用餐', 'FEEDING', 8, '张三', 5, '李峰', 'OVERDUE', 'NORMAL', '2020-08-08', '08:00', '08:30', None, None, None, 30),
    (4, 1, '辅助洗澡', 'BATHING', 8, '张三', 5, '李峰', 'ABNORMAL', 'NORMAL', '2020-08-08', '08:00', '08:30', None, None, None, 40),

    # 丽丽 elderly_id=2 的任务
    (5, 2, '晨起', 'DAILY', 9, '李秀芳', 5, '李峰', 'IN_PROGRESS', 'HIGH', '2020-08-08', '07:30', '08:00', '辅助起床洗漱', None, None, 100),
    (6, 2, '辅助吃药', 'MEDICATION', 9, '李秀芳', 5, '李峰', 'IN_PROGRESS', 'URGENT', '2020-08-08', '08:00', '08:15', '餐前胰岛素+降压药', None, None, 80),
    (7, 2, '协助用餐', 'FEEDING', 9, '李秀芳', 5, '李峰', 'COMPLETED', 'NORMAL', '2020-08-08', '12:00', '12:30', None, '2020-08-08 12:35:00', '进食顺利', 30),
    (8, 2, '午间休息', 'DAILY', 9, '李秀芳', 5, '李峰', 'IN_PROGRESS', 'LOW', '2020-08-08', '13:00', '14:30', '协助午休', None, None, 20),
    (9, 2, '康复训练', 'EXERCISE', 9, '李秀芳', 5, '李峰', 'IN_PROGRESS', 'NORMAL', '2020-08-08', '15:00', '15:30', '肢体被动活动', None, None, 50),
    (10, 2, '协助洗澡', 'BATHING', 9, '李秀芳', 5, '李峰', 'COMPLETED', 'NORMAL', '2020-08-07', '19:00', '19:30', None, '2020-08-07 19:40:00', '完成', 40),

    # 汪峰 elderly_id=3 的任务
    (11, 3, '晨起', 'DAILY', 10, '黄翠花', 5, '李峰', 'IN_PROGRESS', 'HIGH', '2020-08-08', '07:00', '07:30', '重度护理-全程辅助', None, None, 100),
    (12, 3, '辅助吃药', 'MEDICATION', 10, '黄翠花', 5, '李峰', 'IN_PROGRESS', 'URGENT', '2020-08-08', '08:00', '08:15', '多种慢病用药', None, None, 80),
    (13, 3, '协助用餐', 'FEEDING', 10, '黄翠花', 5, '李峰', 'OVERDUE', 'HIGH', '2020-08-08', '12:00', '12:30', '需喂食', None, None, 50),
    (14, 3, '辅助洗澡', 'BATHING', 10, '黄翠花', 5, '李峰', 'ABNORMAL', 'HIGH', '2020-08-08', '18:00', '18:30', '需两人协助', None, None, 60),
    (15, 3, '晚间护理', 'DAILY', 10, '黄翠花', 5, '李峰', 'IN_PROGRESS', 'NORMAL', '2020-08-08', '20:00', '20:30', '擦身+换衣+如厕辅助', None, None, 40),

    # 额外填充一些其他老人的数据让列表更丰富
    (16, 4, '晨起', 'DAILY', 8, '张海迪', 5, '王秀英', 'COMPLETED', 'NORMAL', '2020-08-08', '07:00', '07:30', None, '2020-08-08 07:35:00', '', 100),
    (17, 4, '散步陪伴', 'ACCOMPANY', 8, '张海迪', 5, '王秀英', 'IN_PROGRESS', 'LOW', '2020-08-08', '10:00', '10:30', '院内花园散步', None, None, 20),
    (18, 5, '晨起', 'DAILY', 9, '李秀芳', 5, '王秀英', 'IN_PROGRESS', 'HIGH', '2020-08-08', '07:30', '08:00', None, None, None, 100),
    (19, 5, '吸痰护理', 'MEDICATION', 9, '李秀芳', 5, '王秀英', 'IN_PROGRESS', 'URGENT', '2020-08-08', '09:00', '09:15', '定时吸痰', None, None, 80),
    (20, 6, '晨起', 'DAILY', 10, '黄翠花', 5, '王秀英', 'COMPLETED', 'NORMAL', '2020-08-08', '06:30', '07:00', None, '2020-08-08 07:05:00', '', 100),
    (21, 6, '协助用餐', 'FEEDING', 10, '黄翠花', 5, '王秀英', 'IN_PROGRESS', 'HIGH', '2020-08-08', '11:30', '12:00', None, None, None, 50),
]

cur.executemany("""
INSERT INTO caregiver_task 
(task_id, elderly_id, task_name, task_type, assignee_id, assignee_name, creator_id, creator_name,
 status, priority, scheduled_date, start_time, end_time, description, completed_at, complete_remark, reward_points)
VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)
""", tasks_data)
print(f'Inserted {len(tasks_data)} tasks')

# Task items (待办事项) - for 晨起 task (id=1) as shown in screenshot
items_data = [
    # task_id=1 晨起的待办事项 (screenshot 3)
    (1, 1, '辅助洗头', 1, 0, None),
    (2, 1, '辅助刷牙', 2, 0, None),
    (3, 1, '辅助洗澡', 3, 0, None),
    (4, 1, '辅助如厕', 4, 0, None),
    # task_id=5 丽丽的晨起
    (5, 5, '辅助起床', 1, 1, '2020-08-08 07:35'),
    (6, 5, '洗脸洗手', 2, 1, '2020-08-08 07:38'),
    (7, 5, '更换衣物', 3, 0, None),
    (8, 5, '梳头整理', 4, 0, None),
    # task_id=11 汪峰的晨起
    (9, 11, '辅助起床移位', 1, 0, None),
    (10, 11, '口腔清洁', 2, 0, None),
    (11, 11, '全身擦浴', 3, 0, None),
    (12, 11, '如厕护理', 4, 0, None),
    (13, 11, '更换纸尿裤', 5, 0, None),
    (14, 11, '穿衣整理', 6, 0, None),
]

cur.executemany("""
INSERT INTO caregiver_task_item (item_id, task_id, item_name, item_order, is_completed, completed_at)
VALUES (%s,%s,%s,%s,%s,%s)
""", items_data)
print(f'Inserted {len(items_data)} items')

# Task logs (任务日志)
logs_data = [
    (1, 1, 'CREATE', '系统创建了晨起的任务给张海迪', '系统', '2020-03-03 16:00:00'),
    (2, 1, 'LOG', '张海迪开始执行晨起任务', '张海迪', '2020-03-03 16:05:00'),
    (3, 5, 'CREATE', '系统创建了晨起的任务给李秀芳', '系统', '2020-04-04 07:25:00'),
    (4, 5, 'LOG', '已完成辅助起床和洗漱', '李秀芳', '2020-04-04 07:40:00'),
    (5, 11, 'CREATE', '系统创建了晨起的任务给黄翠花', '系统', '2020-05-05 06:55:00'),
    (6, 2, 'COMPLETE', '任务已完成，获得50积分奖励', '张三', '2020-08-08 08:35:00'),
]

cur.executemany("""
INSERT INTO caregiver_task_log (log_id, task_id, action_type, content, operator_name, created_at)
VALUES (%s,%s,%s,%s,%s,%s)
""", logs_data)
print(f'Inserted {len(logs_data)} logs')

conn.commit()
conn.close()
print('\nAll demo data inserted!')
