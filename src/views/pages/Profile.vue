<template>
  <div class="profile-page">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>个人信息维护</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-form :model="form" label-width="100px" class="form-container">
        <el-form-item label="用户ID">
          <el-input v-model="form.id" disabled />
        </el-form-item>

        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入新用户名" />
        </el-form-item>

        <el-form-item label="角色">
          <el-tag type="info">{{ form.role }}</el-tag>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="onSubmit">保存修改</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const form = ref({
  id: '',
  username: '',
  role: ''
})

// 页面加载时从本地读取用户信息
onMounted(() => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  form.value.id = user.id
  form.value.username = user.username
  form.value.role = user.role
})

const resetForm = () => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  form.value.username = user.username
}

const onSubmit = async () => {
  try {
    const response = await axios.put('/api/users/updateUsername', {
      id: form.value.id,
      username: form.value.username
    })
    ElMessage.success('用户名修改成功！')

    // 更新本地存储
    localStorage.setItem(
      'user',
      JSON.stringify({
        ...JSON.parse(localStorage.getItem('user') || '{}'),
        username: form.value.username
      })
    )
    router.push('/home')
  } catch (error) {
    ElMessage.error('修改失败，请稍后重试！')
  }
}
</script>

<style scoped>
.profile-page {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
}
.box-card {
  width: 500px;
}
.form-container {
  margin-top: 20px;
}
</style>
