<script lang="ts" setup>
import { reactive } from 'vue'
import { userApi } from '../../api/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
// do not use same name with ref
const form = reactive({
  username: '',
  password: ''
})
const router = useRouter()
const onSubmit = async () => {
  try {
        const response = await userApi.login(
          form.username, 
          form.password
        ) as any
        setTimeout(() => {
          localStorage.setItem('user', JSON.stringify({ id:response.id,username:response.username,role:response.role}))
          router.push('/Home')
        }, 500)
      } catch (error) {
        ElMessage.error('登录失败：请检查用户名和密码！')
      }
}
</script>

<template>
  
    <el-container class = "common-layout">
    <el-card class="box-card">
    <template #header>
      <div class="card-header">
      <el-header class = "logHeader">
        <header>
            <h1>欢迎来到江南大学设备管理系统</h1>
        </header>
      </el-header>
      </div>
    </template>
    <el-main class = "logMain">
    <el-form :model="form" label-width="120px">
        <el-form-item label="用户名">
        <el-input v-model="form.username" placeholder="请输入用户名" required = "true"/>
        </el-form-item>
        <el-form-item label="密码">
        <el-input v-model="form.password" 
        placeholder="请输入密码" 
        type="password" show-password
        required = "true"/>
        </el-form-item>
        <el-form-item>
        
        <el-button type="primary" @click="onSubmit">登录</el-button>
        </el-form-item>
    </el-form>
    </el-main>
    <div align-self = "flex-end">
        <router-link to = "/register">注册</router-link>
    </div> 
    </el-card>
    <el-footer class = "logFooter">
        <div id="little-tip">
            默认遵守《江南大学设备预约租借条例》
        </div>
    </el-footer>
  </el-container>
</template>


<style scoped>
#little-tip {
  font-size: 15px;
  color: gray;
}

.common-layout {
  height: 100vh;
  width: 100vw;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  justify-content: center;
  align-items: center;
}
.box-card
{
  width:60vw;
  display:flex;
  flex-direction: column;
}

.logHeader {
  min-height: 100px;
  width: 100%;
  margin-top: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logHeader h1 {
  margin: 0;
  font-size: 24px;
  color: #333;
  font:bolder;
}

.logMain {
  flex: 1;  
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: flex-start; 
  padding: 20px;
  overflow: auto;
}

.logFooter {
  width: 100%;
  text-align: center;
  background: #f5f7fa;
  border-top: 1px solid #e4e7ed;
  bottom:0px;
  position:fixed;
  display:flex;
  justify-content: center;
  flex-direction: column;
  }
</style>