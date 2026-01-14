import axios from 'axios'

const api = axios.create({
  baseURL: '/api/users',
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器，添加token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器
api.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const userApi = {
  login(username, password) {
    return api.post('/login', { username, password })
  },
  
  register(username, password, role) {
    return api.post('/register', { username, password, role })
  },
  
  getAllUsers() {
    return api.get('/')
  },
  
  getUserById(id) {
    return api.get(`/${id}`)
  },

  importUsers(users,id)
  {
    return api.post('uploadUsers',{users,id})
  },
  getSubUser(id)
  {
    return api.get(`/SubUser/${id}`)
  }
  
}

