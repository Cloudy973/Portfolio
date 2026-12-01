import { writeFile } from 'node:fs/promises'
import { shops, foods, gifts } from '../frontend/eatwhat_食刻校园前端/src/mock/index.js'

const q = value => value == null ? 'NULL' : `'${String(value).replaceAll('\\', '\\\\').replaceAll("'", "''")}'`
const statements = ['USE eatwhat;', 'SET NAMES utf8mb4;']
for (const s of shops) statements.push(`INSERT IGNORE INTO food_shop(id,shop_name,address,status) VALUES(${s.id},${q(s.name)},${q(s.address)},1);`)
for (const f of foods) {
  const categoryId = `(SELECT id FROM food_category WHERE category_name=${q(f.category)})`
  statements.push(`INSERT IGNORE INTO food(id,food_name,image,category_id,price,shop_id,status) VALUES(${f.id},${q(f.name)},${q(f.image)},${categoryId},${Number(f.price)},${f.shopId},${f.onSale ? 1 : 0});`)
}
for (const g of gifts) statements.push(`INSERT IGNORE INTO campus_gift(id,gift_name,image,description,points,stock,status) VALUES(${g.id},${q(g.name)},${q(g.image)},${q(g.desc)},${Number(g.points)},${Number(g.stock)},${g.onSale ? 1 : 0});`)
await writeFile(new URL('../src/main/resources/demo-data.sql', import.meta.url), `${statements.join('\n')}\n`, 'utf8')
console.log(`Wrote ${shops.length} shops, ${foods.length} foods, ${gifts.length} gifts.`)
