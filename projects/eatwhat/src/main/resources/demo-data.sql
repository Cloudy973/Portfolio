USE eatwhat;
SET NAMES utf8mb4;
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (1, '椒香鸡黄焖鸡', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (2, '西雅苏新疆炒米粉', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (3, '灌汤烧饼', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (4, '韩家偶吧米粉热干面', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (5, '兰州牛肉面', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (6, '木桶饭大盘鸡', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (7, '东北嘎嘎香黏糊麻辣烫', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (8, '一碗面', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (9, '湖南米粉', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (10, '学苑美食', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (11, '霍记麻辣米线', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (12, '广东肠粉', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (13, '上吉铺黄焖鸡烤鱼饭', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (14, '甜啦啦', '校南门小吃街', 1);
INSERT IGNORE INTO food_shop(id, shop_name, address, status)
VALUES (15, '茶瀑布', '校南门小吃街', 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (1, '黄焖鸡', '/foods/1.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 1, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (2, '椒香鱼豆腐', '/foods/2.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 1, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (3, '椒香甜不辣', '/foods/3.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 1, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (4, '椒香千叶豆腐', '/foods/4.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 1, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (5, '黄焖鸡金针菇', '/foods/5.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 1, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (6, '黄焖鸡豆皮', '/foods/6.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 1, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (7, '鸡肉炒馕', '/foods/7.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 2, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (8, '火腿蟹排炒米粉', '/foods/8.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 2, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (9, '鱼豆腐炒米粉', '/foods/9.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 2, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (10, '蟹排炒米粉', '/foods/10.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 2, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (11, '鸡肉炒米粉', '/foods/11.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 2, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (12, '牛肉炒米粉', '/foods/12.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 2, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (13, '肉夹馍', '/foods/13.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 3, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (14, '裹凉皮', '/foods/14.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 3, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (15, '凉皮', '/foods/15.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 3, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (16, '热干面', '/foods/16.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 3, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (17, '土豆粉', '/foods/17.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 3, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (18, '酸辣粉', '/foods/18.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 3, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (19, '原味热干面', '/foods/19.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 4, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (20, '招牌麻辣烫', '/foods/20.png', (SELECT id FROM food_category WHERE category_name = '麻辣烫'), 18, 4, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (21, '麻酱鸡汤米线', '/foods/21.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 4, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (22, '原味番茄米线', '/foods/22.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 4, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (23, '酸菜肉酱米线', '/foods/23.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 4, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (24, '金汤肥牛米线', '/foods/24.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 4, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (25, '新疆牛肉炒面', '/foods/25.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 5, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (26, '牛肉拉面', '/foods/26.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 5, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (27, '牛肉烩面', '/foods/27.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 5, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (28, '土豆牛肉盖饭', '/foods/28.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 5, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (29, '番茄鸡蛋拌面', '/foods/29.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 5, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (30, '手工牛肉水饺', '/foods/30.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 5, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (31, '尖椒肉丝木桶饭', '/foods/31.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 6, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (32, '鱼香肉丝木桶饭', '/foods/32.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 6, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (33, '宫保鸡丁木桶饭', '/foods/33.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 6, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (34, '土豆回锅肉木桶饭', '/foods/34.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 6, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (35, '土豆鸡丁木桶饭', '/foods/35.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 6, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (36, '西红柿鸡蛋木桶饭', '/foods/36.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 6, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (37, '麻辣拌面', '/foods/37.png', (SELECT id FROM food_category WHERE category_name = '麻辣烫'), 18, 7, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (38, '东北黏糊麻辣烫', '/foods/38.png', (SELECT id FROM food_category WHERE category_name = '麻辣烫'), 18, 7, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (39, '麻酱宽粉拌面', '/foods/39.png', (SELECT id FROM food_category WHERE category_name = '麻辣烫'), 18, 7, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (40, '奶香麻辣烫', '/foods/40.png', (SELECT id FROM food_category WHERE category_name = '麻辣烫'), 18, 7, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (41, '酸甜麻辣烫', '/foods/41.png', (SELECT id FROM food_category WHERE category_name = '麻辣烫'), 18, 7, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (42, '牛筋面拌菜', '/foods/42.png', (SELECT id FROM food_category WHERE category_name = '麻辣烫'), 18, 7, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (43, '凉拌鸡丝拌面', '/foods/43.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 8, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (44, '番茄鸡蛋汤面', '/foods/44.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 8, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (45, '酥肉砂锅面', '/foods/45.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 8, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (46, '鸡蛋韭菜水饺', '/foods/46.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 8, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (47, '新品葱油拌面', '/foods/47.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 8, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (48, '青椒鸡蛋捞面', '/foods/48.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 8, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (49, '木耳肉丝粉', '/foods/49.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 9, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (50, '鸡蛋炒粗米粉', '/foods/50.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 9, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (51, '鸡蛋炒河粉', '/foods/51.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 9, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (52, '牛肉码子粉', '/foods/52.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 9, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (53, '酸辣肉丝粉', '/foods/53.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 9, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (54, '红烧排骨粉', '/foods/54.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 9, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (55, '炒面', '/foods/55.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 10, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (56, '炒米线', '/foods/56.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 10, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (57, '泡馍', '/foods/57.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 10, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (58, '酸辣粉', '/foods/58.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 10, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (59, '炒烩面', '/foods/59.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 10, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (60, '牛肉面', '/foods/60.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 10, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (61, '霍记砂锅米线', '/foods/61.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 11, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (62, '砂锅土豆粉', '/foods/62.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 11, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (63, '鸡丁刀削面', '/foods/63.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 11, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (64, '鸡丁牛肉面', '/foods/64.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 11, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (65, '砂锅牛肉面', '/foods/65.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 11, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (66, '霍记米线加鸡蛋', '/foods/66.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 11, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (67, '螺蛳粉', '/foods/67.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 11, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (68, '番茄螺蛳粉', '/foods/68.png', (SELECT id FROM food_category WHERE category_name = '面食'), 12, 11, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (69, '双蛋肠粉', '/foods/69.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 12, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (70, '鸡蛋虾仁肠粉', '/foods/70.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 12, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (71, '鸡蛋火腿肠粉', '/foods/71.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 12, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (72, '鸡蛋玉米肠粉', '/foods/72.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 12, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (73, '鸡蛋瘦肉肠粉', '/foods/73.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 12, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (74, '鸡蛋培根肠粉', '/foods/74.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 12, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (75, '鸡蛋腊肠肠粉', '/foods/75.png', (SELECT id FROM food_category WHERE category_name = '小吃'), 8, 12, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (76, '黄焖鸡', '/foods/76.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 13, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (77, '香辣烤鱼饭', '/foods/77.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 13, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (78, '孜然烤鱼饭', '/foods/78.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 13, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (79, '番茄烤鱼饭', '/foods/79.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 13, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (80, '蒜香烤鱼饭', '/foods/80.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 13, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (81, '香辣啵啵鱼', '/foods/81.png', (SELECT id FROM food_category WHERE category_name = '盖饭'), 15, 13, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (82, '黑糖珍珠奶茶', '/foods/82.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 14, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (83, '一桶全家福', '/foods/83.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 14, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (84, '清风茉白鲜奶茶', '/foods/84.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 14, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (85, '葡萄晶球', '/foods/85.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 14, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (86, '莓好桃桃', '/foods/86.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 14, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (87, '百香果菠萝', '/foods/87.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 14, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (88, '黑珍珠牛奶奶茶', '/foods/88.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 15, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (89, '杨枝甘露', '/foods/89.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 15, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (90, '生椰马蹄露', '/foods/90.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 15, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (91, '茉莉绿茶', '/foods/91.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 15, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (92, '白桃乌龙茶', '/foods/92.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 15, 1);
INSERT IGNORE INTO food(id, food_name, image, category_id, price, shop_id, status)
VALUES (93, '葡萄冻冻', '/foods/93.png', (SELECT id FROM food_category WHERE category_name = '饮品'), 9, 15, 1);
INSERT IGNORE INTO campus_gift(id, gift_name, image, description, points, stock, status)
VALUES (1, '校园帆布袋', '/gifts/1.png', '印有校园 logo 的帆布包，日常百搭。', 80, 999, 1);
INSERT IGNORE INTO campus_gift(id, gift_name, image, description, points, stock, status)
VALUES (2, '定制马克杯', '/gifts/2.png', '陶瓷材质，容量 350ml，可定制名字。', 60, 999, 1);
INSERT IGNORE INTO campus_gift(id, gift_name, image, description, points, stock, status)
VALUES (4, '校园地图明信片套装', '/gifts/4.png', '一套 8 张手绘校园地图明信片。', 30, 999, 1);
INSERT IGNORE INTO campus_gift(id, gift_name, image, description, points, stock, status)
VALUES (5, '定制钥匙扣', '/gifts/5.png', '可定制名字的校园主题钥匙扣。', 50, 999, 1);
INSERT IGNORE INTO campus_gift(id, gift_name, image, description, points, stock, status)
VALUES (6, '笔记本套装', '/food-placeholder.jpg', '三本装，不同尺寸，学习办公都能用。', 100, 999, 0);