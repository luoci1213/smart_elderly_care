import pymysql, json

conn = pymysql.connect(host='localhost', user='root', password='123456', database='smart_elderly_care', charset='utf8mb4')
cur = conn.cursor()

# 1. 部门表
cur.execute("""
CREATE TABLE IF NOT EXISTS res_department (
    id INT PRIMARY KEY AUTO_INCREMENT,
    dept_name VARCHAR(50) NOT NULL COMMENT '部门名称',
    parent_id INT DEFAULT 0 COMMENT '上级部门ID，0为顶级',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表'
""")

# 2. 岗位表
cur.execute("""
CREATE TABLE IF NOT EXISTS res_position (
    id INT PRIMARY KEY AUTO_INCREMENT,
    post_name VARCHAR(50) NOT NULL COMMENT '岗位名称',
    permissions TEXT COMMENT '权限配置JSON',
    account_count INT DEFAULT 0 COMMENT '关联账号数',
    creator VARCHAR(50) COMMENT '创建人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表'
""")

# 3. 员工表
cur.execute("""
CREATE TABLE IF NOT EXISTS res_employee (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '员工姓名',
    avatar VARCHAR(255) COMMENT '头像路径',
    phone VARCHAR(20) COMMENT '联系方式',
    id_card VARCHAR(18) COMMENT '身份证号',
    dept_id INT DEFAULT 0 COMMENT '所属部门ID',
    dept_name VARCHAR(50) COMMENT '所属部门名称',
    position_id INT DEFAULT 0 COMMENT '所属岗位ID',
    position_name VARCHAR(50) COMMENT '所属岗位名称',
    account VARCHAR(50) COMMENT '账号',
    password VARCHAR(100) COMMENT '密码',
    is_caregiver TINYINT DEFAULT 0 COMMENT '是否护工 0否1是',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态 ACTIVE启用 DISABLED停用',
    creator VARCHAR(50) COMMENT '创建人',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表'
""")

# 部门数据
departments = [
    (1, '无锡市梅村养老院', 0, 1),
    (2, '人事部', 1, 1),
    (3, '管理一组', 2, 1), (4, '管理二组', 2, 2), (5, '管理三组', 2, 3), (6, '管理四组', 2, 4),
    (7, '财务部', 1, 2),
    (8, '行政部', 1, 3),
    (9, '管理一组', 8, 1), (10, '管理二组', 8, 2), (11, '管理三组', 8, 3), (12, '管理四组', 8, 4),
    (13, '销售部', 1, 4),
    (14, '管理一组', 13, 1), (15, '管理二组', 13, 2), (16, '管理三组', 13, 3), (17, '管理四组', 13, 4),
    (18, '市场部', 1, 5),
    (19, '管理一组', 18, 1), (20, '管理二组', 18, 2), (21, '管理三组', 18, 3), (22, '管理四组', 18, 4),
]
for d in departments:
    cur.execute('INSERT IGNORE INTO res_department (id, dept_name, parent_id, sort_order) VALUES (%s,%s,%s,%s)', d)

# 岗位数据
perm_base = ['工作台','膳食管理','出院管理','配送管理','套餐管理','人事管理','部门管理','岗位管理','员工管理','基础数据','房间设置','房间类型管理','床位类型管理','服务类型管理','账号设置']
positions = [
    (1, '管理员', 3, '徐晓迪'),
    (2, '企业管理员', 2, '李明'),
    (3, '安防管理员', 1, '王峰'),
    (4, '环保管理员', 0, '徐晓迪'),
    (5, '设备管理员', 4, '徐晓迪'),
]
for p in positions:
    perms = json.dumps(perm_base[:p[2]], ensure_ascii=False)
    cur.execute('INSERT IGNORE INTO res_position (id, post_name, permissions, account_count, creator) VALUES (%s,%s,%s,%s,%s)',
               (p[0], p[1], perms, p[2], p[3]))

# 员工数据
employees = [
    (1,'张晓雅','/uploads/avatars/e1.png','17768089870','320723871887323',7,'安防部',3,'安防检测员','zhangxiaoya','123456',0,'ACTIVE','徐晓迪'),
    (2,'李梦辰','/uploads/avatars/e2.png','17687283458','320723871887324',2,'人事部',2,'人事经理','limengchen','123456',1,'ACTIVE','李明'),
    (3,'王海峰','/uploads/avatars/e3.png','15587872345','320723871887321',8,'环保部',4,'环保监测员','wanghaifeng','123456',0,'ACTIVE','王峰'),
    (4,'张晓雅','/uploads/avatars/e4.png','17768089870','320723871887323',7,'安防部',3,'安防检测员','zhangxiaoya2','123456',0,'ACTIVE','徐晓迪'),
    (5,'李梦辰','/uploads/avatars/e5.png','17687283458','320723871887323',2,'人事部',2,'人事经理','limengchen2','123456',1,'ACTIVE','徐晓迪'),
    (6,'王海峰','/uploads/avatars/e6.png','15587872345','320723871887323',8,'环保部',4,'环保监测员','wanghaifeng2','123456',0,'ACTIVE','徐晓迪'),
    (7,'张晓雅','/uploads/avatars/e7.png','17768089870','320723871887323',7,'安防部',3,'安防检测员','zhangxiaoya3','123456',0,'ACTIVE','李明'),
    (8,'李梦辰','/uploads/avatars/e8.png','17687283458','320723871887323',2,'人事部',2,'人事经理','limengchen3','123456',1,'ACTIVE','王峰'),
    (9,'王海峰','/uploads/avatars/e9.png','15587872345','320723871887323',8,'环保部',4,'环保监测员','wanghaifeng3','123456',0,'ACTIVE','徐晓迪'),
    (10,'张晓雅','/uploads/avatars/e10.png','17768089870','320723871887323',7,'安防部',3,'安防检测员','zhangxiaoya4','123456',0,'ACTIVE','徐晓迪'),
]
for e in employees:
    sql = "INSERT IGNORE INTO res_employee (id,name,avatar,phone,id_card,dept_id,dept_name,position_id,position_name,account,password,is_caregiver,status,creator) VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)"
    cur.execute(sql, e)

conn.commit()
print('Tables and data OK')
cur.execute('SELECT COUNT(*) FROM res_department'); print(f'Departments: {cur.fetchone()[0]}')
cur.execute('SELECT COUNT(*) FROM res_position'); print(f'Positions: {cur.fetchone()[0]}')
cur.execute('SELECT COUNT(*) FROM res_employee'); print(f'Employees: {cur.fetchone()[0]}')
cur.close()
conn.close()
