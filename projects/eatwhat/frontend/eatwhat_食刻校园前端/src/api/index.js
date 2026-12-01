import axios from 'axios'

// 默认走同源相对路径：开发时由 Vite 代理 /api 到后端，打包后由 Nginx 反向代理 /api，
// 这样本机、局域网、公网（隧道/云服务器）都不用改代码，也不会出现“朋友浏览器访问 localhost”的问题。
const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1', timeout: 10000 })
api.interceptors.request.use(config => {
  const user = JSON.parse(localStorage.getItem('campusUser') || 'null')
  if (user?.id) config.headers['X-User-Id'] = user.id
  return config
})
api.interceptors.response.use(r => r.data, error => Promise.reject(new Error(error.response?.data?.message || error.response?.data?.detail || error.message || '请求失败')))
export const authApi = { login: data => api.post('/auth/login', data), register: data => api.post('/auth/register', data) }
export const foodApi = { list: params => api.get('/foods', { params }), detail: id => api.get(`/foods/${id}`), shop: id => api.get(`/shops/${id}`), categories: () => api.get('/categories') }
export const favoriteApi = { list: () => api.get('/favorites'), add: id => api.post(`/favorites/${id}`), remove: id => api.delete(`/favorites/${id}`) }
export const checkinApi = { create: data => api.post('/checkins', data), mine: () => api.get('/me/checkins'), update: (id,data) => api.put(`/me/checkins/${id}`,data), remove: id => api.delete(`/me/checkins/${id}`) }
export const giftApi = { list: () => api.get('/gifts'), exchange: id => api.post(`/gifts/${id}/exchange`), mine: () => api.get('/me/exchanges') }
export const userApi = { me: () => api.get('/me'), updateProfile: data => api.put('/me/profile',data), points: () => api.get('/me/points'), ranking: params => api.get('/ranking', { params }) }
export const adminApi = {
 shops: () => api.get('/admin/shops'), saveShop: x => x.id ? api.put(`/admin/shops/${x.id}`, x) : api.post('/admin/shops', x), deleteShop: id => api.delete(`/admin/shops/${id}`),
 categories: () => api.get('/admin/categories'), saveCategory: x => x.id ? api.put(`/admin/categories/${x.id}`, x) : api.post('/admin/categories', x), deleteCategory: id => api.delete(`/admin/categories/${id}`),
 foods: () => api.get('/admin/foods'), saveFood: x => x.id ? api.put(`/admin/foods/${x.id}`, x) : api.post('/admin/foods', x), deleteFood: id => api.delete(`/admin/foods/${id}`),
 gifts: () => api.get('/admin/gifts'), saveGift: x => x.id ? api.put(`/admin/gifts/${x.id}`, x) : api.post('/admin/gifts', x), deleteGift: id => api.delete(`/admin/gifts/${id}`),
 users: () => api.get('/admin/users'), setUserStatus: (id,status) => api.put(`/admin/users/${id}/status`,{status}),
 exchanges: () => api.get('/admin/exchanges'), receive: id => api.put(`/admin/exchanges/${id}/receive`),
}
export default api

export const normalizeFood = f => ({ ...f, name: f.name ?? f.food_name, category: f.category ?? f.category_name, shop: f.shop ?? f.shop_name, shopId: f.shopId ?? f.shop_id, onSale: f.onSale === true || f.onSale === 1 || f.status === 1, desc: f.desc || '' })
