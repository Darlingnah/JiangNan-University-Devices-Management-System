<template>
  <div class="manage-page">
    <div class="header-bg-accent"></div>

    <div class="manage-content">
      <div class="page-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>设备管理</el-breadcrumb-item>
          </el-breadcrumb>
          <h2 class="page-title">实验室设备管理系统</h2>
        </div>
        <div class="header-right">
          
          <el-input v-model="searchId" placeholder="查询方式：输入ID" class="search-input" clearable @clear="getList" @keyup.enter="handleSearch">
            
            <template #append>
              <el-button @click="handleSearch">搜索</el-button>
            </template>
          </el-input> 

          <el-button type="primary" size="large" @click="openAddDialog" class="add-btn">
            <el-icon><Plus /></el-icon> 录入新设备
          </el-button>
        </div>
      </div>

      <el-card class="main-table-card" shadow="always">
        <el-table 
          :data="deviceList" 
          v-loading="loading" 
          style="width: 100%" 
          stripe border
        >
          <el-table-column prop="id" label="设备ID" width="100" align="center" />
          <el-table-column prop="deviceNo" label="资产编号" width="120" />
          <el-table-column prop="name" label="设备名称" min-width="180">
          </el-table-column>
          <el-table-column prop="brand" label="品牌" width="120" />
          <el-table-column prop="type" label="规格型号" min-width="150" />
          <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="150" align="center">
      
          </el-table-column>
          
          
          <el-table-column label="操作" width="180" align="center" fixed="right">
            <template #default="scope">
              <el-button type="primary" link @click="openEditDialog(scope.row)">
                <el-icon><Edit /></el-icon> 修改
              </el-button>
              <el-button type="danger" link @click="handleDelete(scope.row.id)">
                <el-icon><Delete /></el-icon> 移除
              </el-button>
            </template>
          </el-table-column>




        </el-table>
      </el-card>
    </div>

    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '修改设备信息' : '录入新设备资产'" width="450px">
      <el-form :model="deviceForm" label-position="top">
        <el-form-item label="设备名称">
          <el-input v-model="deviceForm.name" />
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="deviceForm.brand" />
        </el-form-item>
        <el-form-item label="规格型号">
          <el-input v-model="deviceForm.type" />
        </el-form-item>
        <el-form-item label="资产编号">
          <el-input v-model="deviceForm.deviceNo" :disabled="isEdit" />
        </el-form-item>

        <el-form-item label="详细描述">
          <el-input 
            v-model="deviceForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入设备的详细说明（如配件、存放地点等）" 
          />
        </el-form-item>




      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Edit, Monitor, Search } from '@element-plus/icons-vue'

const deviceList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false) 
const searchId = ref('') 
const deviceForm = ref({ id: null, name: '', type: '', deviceNo: '',
  brand: '', description: '' })


const statusMap = {
  'BORROWED': { type: 'success' },
  'IN_STOCK': { type: 'warning' },
  'RESERVED': { type: 'primary' },
  'RETURNING': { type: 'danger' }
}

// 获取全表
const getList = async () => {
  loading.value = true 
  try {
    const res = await axios.get('/api/manage/devices/all')
    if (res.data.code === 200) { deviceList.value = res.data.data }
  } catch (error) { ElMessage.error('获取列表失败') }
  finally { loading.value = false }
}

const handleSearch = async () => {
  // 1. 如果没输内容，恢复显示全部列表
  if (!searchId.value) {
    return getList()
  }

  // 2. 前端简单校验：确保输入的是数字（后端接收的是 Long）
  if (isNaN(searchId.value)) {
    return ElMessage.error('请输入有效的数字ID')
  }

  loading.value = true
  try {
    // 3. 发起请求。注意这里的 URL 拼接方式，完全对应后端的 @PathVariable
    const res = await axios.get(`/api/manage/devices/${searchId.value}`)
    
    if (res.data.code === 200) {
      deviceList.value = [res.data.data]
      ElMessage.success('查询成功')
    } else {
      deviceList.value = []
      ElMessage.warning(res.data.message || '该设备不存在')
    }
  } catch (error) {
    deviceList.value = []
    if (error.response && error.response.status === 404) {
      ElMessage.warning('设备未找到 (404)')
    } else {
      ElMessage.error('查询请求失败')
    }
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => { isEdit.value = false; deviceForm.value = { id: null, name: '', type: '', deviceNo: '' }; dialogVisible.value = true; }
const openEditDialog = (row) => { isEdit.value = true; deviceForm.value = { ...row }; dialogVisible.value = true; }
const submitForm = async () => {
  try {
    const api = isEdit.value ? '/api/manage/devices/update' : '/api/manage/devices/add'
    const method = isEdit.value ? 'put' : 'post'
    const res = await axios[method](api, deviceForm.value)
    if (res.data.code === 200) { ElMessage.success('操作成功'); dialogVisible.value = false; getList(); }
  } catch (e) { ElMessage.error('提交失败') }
}
const handleDelete = (id) => {
  ElMessageBox.confirm('确定移除吗？', '提示', { type: 'warning' }).then(async () => {
    const res = await axios.delete(`/api/manage/devices/delete/${id}`)
    if (res.data.code === 200) { ElMessage.success('移除成功'); getList(); }
  })
}

onMounted(() => getList())
</script>

<style scoped>
.manage-page { min-height: 100vh; background-color: #f4f7f9; position: relative; }
.header-bg-accent { position: absolute; top: 0; left: 0; right: 0; height: 220px; background: linear-gradient(135deg, #1890ff, #0052d9); z-index: 0; }
.manage-content { position: relative; z-index: 1; max-width: 1240px; margin: 0 auto; padding: 30px 20px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 30px; color: white; }
.page-title { font-size: 26px; }
.header-right { display: flex; align-items: center; gap: 15px; }
.search-input { width: 320px; }
:deep(.search-input .el-input__wrapper) { border-radius: 8px 0 0 8px; }
:deep(.search-input .el-input-group__append) { border-radius: 0 8px 8px 0; background-color: white; }
.main-table-card { border-radius: 12px; border: none; }
.device-name-cell { display: flex; align-items: center; gap: 10px; }
.device-icon { color: #1890ff; }
</style>