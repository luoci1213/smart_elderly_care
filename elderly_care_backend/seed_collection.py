import pymysql
from datetime import datetime

conn = pymysql.connect(host='localhost', port=3306, user='root', password='123456',
                       database='smart_elderly_care', charset='utf8mb4')
cur = conn.cursor()

# 建表
cur.execute('DROP TABLE IF EXISTS res_collection')
cur.execute("""
CREATE TABLE res_collection (
  id INT AUTO_INCREMENT PRIMARY KEY,
  elderly_name VARCHAR(50) NOT NULL COMMENT '老人姓名',
  bed_no VARCHAR(20) NOT NULL COMMENT '床位',
  check_in_date DATE NOT NULL COMMENT '入住时间',
  billing_month VARCHAR(10) NOT NULL COMMENT '结算月份 YYYY-MM',
  days INT DEFAULT 30 COMMENT '结算天数',
  bed_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '床位费',
  nursing_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '护理费',
  meal_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '膳食费',
  long_care_deduction DECIMAL(10,2) DEFAULT 0.00 COMMENT '长护险抵扣',
  total_amount DECIMAL(10,2) NOT NULL COMMENT '应收金额',
  paid_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '实收金额',
  deduction_input DECIMAL(10,2) DEFAULT 0.00 COMMENT '长护险抵扣输入值',
  status VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING待缴费/PAID已缴费',
  creator_name VARCHAR(50) DEFAULT '张敏' COMMENT '创建人',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='催收管理-费用结算'
""")
print('Table created')

elderly_names = ['张三','李四','王五','黄柳','王德全','张海天','李梦辰','黄天','赵国峰','刘秀芳',
                 '陈建国','周明','吴芳','郑强','孙丽','钱多多','冯刚','褚建华','卫东','蒋丽',
                 '沈鹏','韩雪','杨光','朱敏','许文','何伟','吕萍','施洋','张磊','曹芳']
beds = ['2楼/201室/01','3楼/301室/01','4楼/401室/01','2楼/201室/02','2楼/201室/03',
        '2楼/201室/04','5楼/501室/01','6楼/601室/01','3楼/302室/01','4楼/402室/01']
months = ['2020-11','2020-12','2021-01','2021-02','2021-03']
check_in_str = '2020-02-02'

bed_fee_val = 3000.00
nursing_fee_val = 2000.00
meal_fee_val = 1000.00

records = []
for i in range(50):
    name = elderly_names[i % len(elderly_names)]
    bed = beds[i % len(beds)]
    month = months[i % len(months)]
    status = 'PENDING' if i % 3 != 0 else 'PAID'
    total = bed_fee_val + nursing_fee_val + meal_fee_val
    paid = total if status == 'PAID' else 0.00
    records.append((name, bed, check_in_str, month, 30, bed_fee_val, nursing_fee_val,
                    meal_fee_val, 0.00, total, paid, 0.00, status))

cur.executemany(
    "INSERT INTO res_collection (elderly_name,bed_no,check_in_date,billing_month,days,"
    "bed_fee,nursing_fee,meal_fee,long_care_deduction,total_amount,paid_amount,"
    "deduction_input,status) VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)",
    records
)
print(f'Inserted {cur.rowcount} rows')

cur.execute("SELECT COUNT(*), SUM(CASE WHEN status='PENDING' THEN 1 ELSE 0 END), "
            "SUM(CASE WHEN status='PAID' THEN 1 ELSE 0 END) FROM res_collection")
print('Stats:', cur.fetchone())
conn.commit()
conn.close()
