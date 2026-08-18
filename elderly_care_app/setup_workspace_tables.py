import pymysql
import json

conn = pymysql.connect(host='127.0.0.1', user='root', password='123456', db='smart_elderly_care', charset='utf8mb4')
cur = conn.cursor()

# 1. 夜巡记录表
cur.execute('''
CREATE TABLE IF NOT EXISTS night_patrol (
  id INT AUTO_INCREMENT PRIMARY KEY,
  patrol_location VARCHAR(100) NOT NULL COMMENT '巡检地点',
  patrol_time DATETIME NOT NULL COMMENT '巡检上报时间',
  reporter_id INT NOT NULL COMMENT '上报人ID',
  reporter_name VARCHAR(50) NOT NULL COMMENT '上报人姓名',
  status ENUM('NORMAL','ABNORMAL') DEFAULT 'NORMAL' COMMENT '巡检结果:正常/异常',
  remark TEXT COMMENT '结果记录/备注',
  images TEXT COMMENT '图片路径JSON数组',
  org_id INT DEFAULT 2 COMMENT '机构ID',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_org_time(org_id, patrol_time),
  INDEX idx_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='夜巡管理记录'
''')

# 2. 错衣/缺衣登记表
cur.execute('''
CREATE TABLE IF NOT EXISTS laundry_registration (
  id INT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(200) NOT NULL COMMENT '标题',
  type ENUM('WRONG_CLOTH','MISSING_CLOTH') NOT NULL COMMENT '类型:错衣/缺衣',
  description TEXT COMMENT '描述',
  images TEXT COMMENT '图片路径JSON数组',
  reporter_id INT NOT NULL COMMENT '登记人ID',
  reporter_name VARCHAR(50) NOT NULL COMMENT '登记人姓名',
  org_id INT DEFAULT 2 COMMENT '机构ID',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_org_type(org_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错衣/缺衣登记'
''')

# 3. 任务交接表
cur.execute('''
CREATE TABLE IF NOT EXISTS task_handover (
  id INT AUTO_INCREMENT PRIMARY KEY,
  elderly_id INT NOT NULL COMMENT '老人ID',
  elderly_name VARCHAR(50) NOT NULL COMMENT '老人姓名',
  bed_no VARCHAR(20) COMMENT '床位',
  care_level VARCHAR(30) COMMENT '护理等级',
  submitter_id INT NOT NULL COMMENT '提交人ID',
  submitter_name VARCHAR(50) NOT NULL COMMENT '提交人姓名',
  receiver_id INT COMMENT '接收人ID',
  receiver_name VARCHAR(50) COMMENT '接收人姓名',
  receive_time DATETIME COMMENT '接收时间',
  status ENUM('PENDING','RECEIVED') DEFAULT 'PENDING' COMMENT '状态:待接收/已接收',
  total_tasks INT DEFAULT 0 COMMENT '总任务数',
  completed_tasks INT DEFAULT 0 COMMENT '已完成任务数',
  task_detail TEXT COMMENT '任务明细JSON',
  org_id INT DEFAULT 2 COMMENT '机构ID',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_org_status(org_id, status),
  INDEX idx_submitter(submitter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务交接'
''')

# 填充夜巡数据
patrol_data = [
    ('1F自行车停车棚', '2025-03-03 15:00:00', 8, '张国峰', 'NORMAL', '巡查正常，无异常情况'),
    ('财务室门口', '2025-03-03 15:00:00', 8, '张囯峰', 'ABNORMAL', '发现门未锁好'),
    ('餐厅正门口', '2025-03-03 15:00:00', 8, '张国峰', 'NORMAL', '正常'),
    ('五楼西面', '2025-03-03 15:00:00', 8, '张国峰', 'ABNORMAL', '灯光故障'),
    ('1F自行车停车棚', '2025-03-04 02:00:00', 9, '李秀芳', 'NORMAL', '夜间巡查正常'),
    ('财务室门口', '2025-03-04 02:00:00', 9, '李秀芳', 'ABNORMAL', '有异响'),
    ('餐厅正门口', '2025-03-04 02:00:00', 9, '李秀芳', 'NORMAL', '正常'),
    ('三楼走廊', '2025-03-04 02:00:00', 9, '李秀芳', 'NORMAL', '正常'),
]
for loc, time_, rid, rname, status, remark in patrol_data:
    cur.execute(
        'INSERT INTO night_patrol(patrol_location,patrol_time,reporter_id,reporter_name,status,remark,org_id) VALUES(%s,%s,%s,%s,%s,%s,2)',
        (loc, time_, rid, rname, status, remark)
    )

# 填充错衣登记数据
laundry_data = [
    ('遗失了一件老人的内衣', 'WRONG_CLOTH', '颜色为红色，品牌为恒源祥，非常重要，希望看到者尽快与我联系！', '["/uploads/laundry/l1.png","/uploads/laundry/l2.png"]', 9, '张海梅'),
    ('遗失了一件老人的内衣', 'MISSING_CLOTH', '颜色为红色，品牌为恒源祥，非常重要，希望看到者尽快与我联系！', '["/uploads/laundry/l3.png","/uploads/laundry/l4.png"]', 9, '张海梅'),
    ('老人的外套拿错了', 'WRONG_CLOTH', '蓝色外套，背后有名字刺绣', '["/uploads/laundry/l5.png"]', 8, '张大勇'),
]
for title, tp, desc, imgs, rid, rname in laundry_data:
    cur.execute(
        'INSERT INTO laundry_registration(title,type,description,images,reporter_id,reporter_name,org_id) VALUES(%s,%s,%s,%s,%s,%s,2)',
        (title, tp, desc, imgs, rid, rname)
    )

# 填充任务交接数据
handover_tasks = [
    {'name': '晨起', 'status': '进行中', 'time': '2025-08-08 8:00~8:30', 'person': '张三', 'elderly': '王五/501-1'},
    {'name': '辅助吃药', 'status': '已完成', 'time': '2025-08-08 8:00~8:30', 'person': '张三', 'elderly': '王五/501-1'},
    {'name': '协助用餐', 'status': '逾期未完成', 'time': '2025-08-08 8:00~8:30', 'person': '张三', 'elderly': '王五/501-1'},
    {'name': '辅助洗澡', 'status': '交接异常', 'time': '2025-08-08 8:00~8:30', 'person': '张三', 'elderly': '王五/501-1'},
]
task_json = json.dumps(handover_tasks, ensure_ascii=False)

handover_data = [
    (1, '张国峰', '501-02', '中度护理', 8, '张国峰', None, None, None, 'PENDING', 10, 5, task_json),
    (1, '张国峰', '501-02', '中度护理', 8, '张国峰', 9, '李四', '2025-02-02 15:00:00', 'RECEIVED', 10, 5, task_json),
]
for eid, ename, bno, cl, sid, sname, rid, rname, rtime, st, tot, comp, td in handover_data:
    cur.execute(
        'INSERT INTO task_handover(elderly_id,elderly_name,bed_no,care_level,submitter_id,submitter_name,receiver_id,receiver_name,receive_time,status,total_tasks,completed_tasks,task_detail,org_id) VALUES(%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,2)',
        (eid, ename, bno, cl, sid, sname, rid, rname, rtime, st, tot, comp, td)
    )

conn.commit()
print('Tables created and data inserted!')
cur.execute('SELECT COUNT(*) FROM night_patrol')
print('night_patrol rows:', cur.fetchone()[0])
cur.execute('SELECT COUNT(*) FROM laundry_registration')
print('laundry_registration rows:', cur.fetchone()[0])
cur.execute('SELECT COUNT(*) FROM task_handover')
print('task_handover rows:', cur.fetchone()[0])
conn.close()
