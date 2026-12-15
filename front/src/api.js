import request from '@/utils/request'

// HTTP 200 也可能是业务失败，例如用户名重复、原密码错误。
async function unwrap(promise) {
  const { data: result } = await promise
  if (result?.code !== 1) throw new Error(result?.msg || '操作失败，请稍后重试')
  return result.data
}

export const userApi = {
  register: form => unwrap(request.post('/user/register', form)),
  login: form => unwrap(request.post('/user/login', form)),
  logout: () => unwrap(request.post('/user/logout', null, { handleRedirect: true })),
  updateInfo: form => unwrap(request.put('/user/info', form)),
  changePassword: form => unwrap(request.put('/user/password', form))
}

export const todoApi = {
  page: params => unwrap(request.get('/todo/page', { params })),
  detail: id => unwrap(request.get(`/todo/${id}`)),
  create: form => unwrap(request.post('/todo', form)),
  update: form => unwrap(request.put('/todo', form)),
  changeStatus: (id, status) => unwrap(request.put(`/todo/status/${status}`, null, { params: { id } })),
  remove: id => unwrap(request.delete('/todo', { params: { id } }))
}
