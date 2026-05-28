import api from './index'

/** 用户登录 */
export function login(data) {
  return api.post('/auth/login', data)
}

/** 用户注册 */
export function register(data) {
  return api.post('/auth/register', data)
}

/** 获取当前用户信息 */
export function getProfile() {
  return api.get('/user/profile')
}

/** 修改个人信息 */
export function updateProfile(data) {
  return api.put('/user/profile', data)
}

/** 修改密码 */
export function changePassword(data) {
  return api.put('/user/password', data)
}
