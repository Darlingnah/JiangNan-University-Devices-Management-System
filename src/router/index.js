import { createRouter, createWebHistory } from 'vue-router'
import LogView from '../views/Login/LogView.vue'
import RegisterView from '../views/Login/RegisterView.vue'
import ShowPage from '../views/ShowPage/ShowView.vue'
import Home from '../views/Home/Home.vue'
import DeviceManage from '../views/Device/DeviceManage.vue' // 引入新组件

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'show',
      redirect: '/Log',
      component: ShowPage,
      children: [
        {
          path: 'Log',
          name: 'log',
          component: LogView,
        },
        {
          path: 'register',
          name: 'register',
          component: RegisterView,
        },
        {
          path: 'Home',
          name: 'Home',
          component: Home,
        },
        // 新增设备管理路由
        {
          path: 'DeviceManage',
          name: 'DeviceManage',
          component: DeviceManage,
        },
        {
          path: '/profile',
          name:  'Profile',
          component: () => import('@/views/pages/Profile.vue') 
        }
      ]
    },
  ],
})

export default router