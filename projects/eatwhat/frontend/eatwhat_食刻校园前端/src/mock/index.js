// ============ mock 数据（图片统一用 public/food-placeholder.jpg） ============
import { reactive } from 'vue'

export const PLACEHOLDER = '/food-placeholder.jpg'

export const categories = ['全部', '面食', '盖饭', '小吃', '麻辣烫', '饮品']

// ============ 店铺与菜单（全部位于校南门小吃街） ============
const shopMenus = [
  { name: '椒香鸡黄焖鸡', dishes: [
    ['黄焖鸡', '盖饭'],
    ['椒香鱼豆腐', '小吃'],
    ['椒香甜不辣', '小吃'],
    ['椒香千叶豆腐', '小吃'],
    ['黄焖鸡金针菇', '盖饭'],
    ['黄焖鸡豆皮', '盖饭'],
  ] },
  { name: '西雅苏新疆炒米粉', dishes: [
    ['鸡肉炒馕', '面食'],
    ['火腿蟹排炒米粉', '面食'],
    ['鱼豆腐炒米粉', '面食'],
    ['蟹排炒米粉', '面食'],
    ['鸡肉炒米粉', '面食'],
    ['牛肉炒米粉', '面食'],
  ] },
  { name: '灌汤烧饼', dishes: [
    ['肉夹馍', '小吃'],
    ['裹凉皮', '小吃'],
    ['凉皮', '小吃'],
    ['热干面', '面食'],
    ['土豆粉', '面食'],
    ['酸辣粉', '面食'],
  ] },
  { name: '韩家偶吧米粉热干面', dishes: [
    ['原味热干面', '面食'],
    ['招牌麻辣烫', '麻辣烫'],
    ['麻酱鸡汤米线', '面食'],
    ['原味番茄米线', '面食'],
    ['酸菜肉酱米线', '面食'],
    ['金汤肥牛米线', '面食'],
  ] },
  { name: '兰州牛肉面', dishes: [
    ['新疆牛肉炒面', '面食'],
    ['牛肉拉面', '面食'],
    ['牛肉烩面', '面食'],
    ['土豆牛肉盖饭', '盖饭'],
    ['番茄鸡蛋拌面', '面食'],
    ['手工牛肉水饺', '小吃'],
  ] },
  { name: '木桶饭大盘鸡', dishes: [
    ['尖椒肉丝木桶饭', '盖饭'],
    ['鱼香肉丝木桶饭', '盖饭'],
    ['宫保鸡丁木桶饭', '盖饭'],
    ['土豆回锅肉木桶饭', '盖饭'],
    ['土豆鸡丁木桶饭', '盖饭'],
    ['西红柿鸡蛋木桶饭', '盖饭'],
  ] },
  { name: '东北嘎嘎香黏糊麻辣烫', dishes: [
    ['麻辣拌面', '麻辣烫'],
    ['东北黏糊麻辣烫', '麻辣烫'],
    ['麻酱宽粉拌面', '麻辣烫'],
    ['奶香麻辣烫', '麻辣烫'],
    ['酸甜麻辣烫', '麻辣烫'],
    ['牛筋面拌菜', '麻辣烫'],
  ] },
  { name: '一碗面', dishes: [
    ['凉拌鸡丝拌面', '面食'],
    ['番茄鸡蛋汤面', '面食'],
    ['酥肉砂锅面', '面食'],
    ['鸡蛋韭菜水饺', '小吃'],
    ['新品葱油拌面', '面食'],
    ['青椒鸡蛋捞面', '面食'],
  ] },
  { name: '湖南米粉', dishes: [
    ['木耳肉丝粉', '面食'],
    ['鸡蛋炒粗米粉', '面食'],
    ['鸡蛋炒河粉', '面食'],
    ['牛肉码子粉', '面食'],
    ['酸辣肉丝粉', '面食'],
    ['红烧排骨粉', '面食'],
  ] },
  { name: '学苑美食', dishes: [
    ['炒面', '面食'],
    ['炒米线', '面食'],
    ['泡馍', '小吃'],
    ['酸辣粉', '面食'],
    ['炒烩面', '面食'],
    ['牛肉面', '面食'],
  ] },
  { name: '霍记麻辣米线', dishes: [
    ['霍记砂锅米线', '面食'],
    ['砂锅土豆粉', '面食'],
    ['鸡丁刀削面', '面食'],
    ['鸡丁牛肉面', '面食'],
    ['砂锅牛肉面', '面食'],
    ['霍记米线加鸡蛋', '面食'],
    ['螺蛳粉', '面食'],
    ['番茄螺蛳粉', '面食'],
  ] },
  { name: '广东肠粉', dishes: [
    ['双蛋肠粉', '小吃'],
    ['鸡蛋虾仁肠粉', '小吃'],
    ['鸡蛋火腿肠粉', '小吃'],
    ['鸡蛋玉米肠粉', '小吃'],
    ['鸡蛋瘦肉肠粉', '小吃'],
    ['鸡蛋培根肠粉', '小吃'],
    ['鸡蛋腊肠肠粉', '小吃'],
  ] },
  { name: '上吉铺黄焖鸡烤鱼饭', dishes: [
    ['黄焖鸡', '盖饭'],
    ['香辣烤鱼饭', '盖饭'],
    ['孜然烤鱼饭', '盖饭'],
    ['番茄烤鱼饭', '盖饭'],
    ['蒜香烤鱼饭', '盖饭'],
    ['香辣啵啵鱼', '盖饭'],
  ] },
  { name: '甜啦啦', dishes: [
    ['黑糖珍珠奶茶', '饮品'],
    ['一桶全家福', '饮品'],
    ['清风茉白鲜奶茶', '饮品'],
    ['葡萄晶球', '饮品'],
    ['莓好桃桃', '饮品'],
    ['百香果菠萝', '饮品'],
  ] },
  { name: '茶瀑布', dishes: [
    ['黑珍珠牛奶奶茶', '饮品'],
    ['杨枝甘露', '饮品'],
    ['生椰马蹄露', '饮品'],
    ['茉莉绿茶', '饮品'],
    ['白桃乌龙茶', '饮品'],
    ['葡萄冻冻', '饮品'],
  ] },
]

// 按品类估算价格
const CAT_PRICE = { 面食: 12, 盖饭: 15, 小吃: 8, 麻辣烫: 18, 饮品: 9 }

// 按品类生成简介
const CAT_DESC = {
  面食: '现做现煮，趁热吃更香。',
  盖饭: '一份管饱，米饭给得实在。',
  小吃: '课间来一份，解馋刚刚好。',
  麻辣烫: '自选配菜，麻辣鲜香。',
  饮品: '现调现做，少冰更好喝。',
}

// 每家店一个主色，卡片底色有区分
const PALETTE = ['#fde68a', '#f9a8d4', '#a78bfa', '#67e8f9', '#a7f3d0', '#fca5a5', '#c4b5fd', '#fdba74']

export const shops = shopMenus.map((s, i) => ({
  id: i + 1,
  name: s.name,
  address: '校南门小吃街',
}))

let foodId = 0
export const foods = shopMenus.flatMap((s, si) =>
  s.dishes.map(([name, category]) => ({
    id: ++foodId,
    name,
    category,
    price: CAT_PRICE[category],
    shopId: si + 1,
    shop: s.name,
    color: PALETTE[si % PALETTE.length],
    desc: CAT_DESC[category],
    onSale: true,
    image: `/foods/${foodId}.png`,
  }))
)

export const gifts = reactive([
  { id: 1, name: '校园帆布袋', points: 80, stock: 999, desc: '印有校园 logo 的帆布包，日常百搭。', onSale: true, color: '#f9a8d4', image: '/gifts/1.png' },
  { id: 2, name: '定制马克杯', points: 60, stock: 999, desc: '陶瓷材质，容量 350ml，可定制名字。', onSale: true, color: '#fde68a', image: '/gifts/2.png' },
  { id: 4, name: '校园地图明信片套装', points: 30, stock: 999, desc: '一套 8 张手绘校园地图明信片。', onSale: true, color: '#67e8f9', image: '/gifts/4.png' },
  { id: 5, name: '定制钥匙扣', points: 50, stock: 999, desc: '可定制名字的校园主题钥匙扣。', onSale: true, color: '#fca5a5', image: '/gifts/5.png' },
  { id: 6, name: '笔记本套装', points: 100, stock: 999, desc: '三本装，不同尺寸，学习办公都能用。', onSale: false, color: '#a7f3d0', image: PLACEHOLDER },
])

export const rankings = [
  { id: 101, username: '吃货大魔王', points: 520, rank: 1 },
  { id: 102, username: '美食捕手', points: 460, rank: 2 },
  { id: 103, username: '饭饭达人', points: 420, rank: 3 },
  { id: 104, username: '番茄炒蛋爱好者', points: 380, rank: 4 },
  { id: 105, username: '校园百事通', points: 340, rank: 5 },
  { id: 106, username: '吃遍食堂', points: 310, rank: 6 },
  { id: 107, username: '奶茶续命', points: 280, rank: 7 },
  { id: 108, username: '芝士就是力量', points: 250, rank: 8 },
  { id: 109, username: '土豆星人', points: 220, rank: 9 },
  { id: 110, username: '川香忠实粉', points: 190, rank: 10 },
]

export const currentUser = reactive({
  id: 1,
  username: '食刻体验官',
  nickname: '食刻体验官',
  avatar: '🍜',
  bio: '今天也要好好吃饭 ♡',
  totalPoints: 160,
  availablePoints: 100,
  rank: 23,
})

export const favoriteIds = [2, 3, 5]

export const pointsRecords = reactive([
  { id: 1, type: '打卡获得', delta: 10, time: '2026-11-20 12:15', before: 150, after: 160 },
  { id: 2, type: '礼品兑换', delta: -30, time: '2026-11-18 18:42', before: 180, after: 150 },
  { id: 3, type: '打卡获得', delta: 10, time: '2026-11-15 13:20', before: 170, after: 180 },
  { id: 4, type: '打卡获得', delta: 10, time: '2026-11-12 11:05', before: 160, after: 170 },
  { id: 5, type: '礼品兑换', delta: -20, time: '2026-11-10 19:30', before: 180, after: 160 },
])

export const checkinRecords = [
  { id: 1, food: foods[0], time: '2026-11-20 12:15', feeling: '黄焖鸡酱香很浓，拌米饭绝了！' },
  { id: 2, food: foods[4], time: '2026-11-15 13:20', feeling: '加了金针菇更下饭，分量也足。' },
  { id: 3, food: foods[6], time: '2026-11-12 11:05', feeling: '炒馕很有嚼劲，新疆风味不错。' },
]

export const exchangeRecords = reactive([
  { id: 1, gift: gifts[0], cost: 30, time: '2026-11-18 18:42', status: 0 },
  { id: 2, gift: gifts[3], cost: 20, time: '2026-11-10 19:30', status: 1 },
])

// 前端模拟兑换服务。后续接入后端时，可在此替换为 API 请求。
export function redeemGift(giftId) {
  const gift = gifts.find(item => item.id === Number(giftId))
  if (!gift || !gift.onSale) return { ok: false, message: '该礼品暂不可兑换' }
  if (gift.stock <= 0) return { ok: false, message: '礼品库存不足' }
  if (currentUser.availablePoints < gift.points) return { ok: false, message: '可用积分不足' }

  const before = currentUser.availablePoints
  currentUser.availablePoints -= gift.points
  gift.stock -= 1
  const now = new Date().toLocaleString('zh-CN', { hour12: false })
  pointsRecords.unshift({
    id: Math.max(0, ...pointsRecords.map(record => record.id)) + 1,
    type: '礼品兑换', delta: -gift.points, time: now, before, after: currentUser.availablePoints,
  })
  exchangeRecords.unshift({
    id: Math.max(0, ...exchangeRecords.map(record => record.id)) + 1,
    gift, cost: gift.points, time: now, status: 0,
  })
  return { ok: true }
}

export const adminUsers = [
  { id: 1, username: '食刻体验官', regTime: '2026-09-01', totalPoints: 160, availablePoints: 100, status: 1 },
  { id: 2, username: '吃货大魔王', regTime: '2026-08-15', totalPoints: 520, availablePoints: 380, status: 1 },
  { id: 3, username: '美食捕手', regTime: '2026-08-20', totalPoints: 460, availablePoints: 320, status: 1 },
  { id: 4, username: '违规用户', regTime: '2026-10-01', totalPoints: 20, availablePoints: 10, status: 0 },
]

export const adminExchanges = [
  { id: 101, username: '食刻体验官', gift: gifts[0], cost: 30, time: '2026-11-18 18:42', status: 0 },
  { id: 102, username: '食刻体验官', gift: gifts[3], cost: 20, time: '2026-11-10 19:30', status: 1 },
  { id: 103, username: '吃货大魔王', gift: gifts[2], cost: 150, time: '2026-11-15 12:00', status: 0 },
  { id: 104, username: '美食捕手', gift: gifts[1], cost: 60, time: '2026-11-05 10:30', status: 1 },
]

export const adminStats = {
  userCount: 48,
  foodCount: foods.length,
  shopCount: shops.length,
  giftCount: gifts.length,
  exchangeCount: 120,
}
