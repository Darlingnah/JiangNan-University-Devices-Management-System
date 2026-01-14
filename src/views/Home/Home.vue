<template>
  <div class="dashboard-wrapper">
    <!-- 1. 顶部导航 -->
    <header class="top-nav">
    <div class="logo-area">
    <el-icon class="logo-icon" :size="24"><Platform /></el-icon>
    <span class="system-name">设备借用预约系统</span>
  </div>
  
  
  <div class="user-actions">
    <el-icon class="nav-icon"><Bell /></el-icon>
    <el-divider direction="vertical" />
    
    <el-dropdown trigger="hover">
      
      <div class="user-info-trigger">
        <el-icon :size="18" style="margin-right: 4px;"><User /></el-icon>
        <span class="role-tag">{{ roleName.value }}</span>
        <el-icon class="el-icon--right"><arrow-down /></el-icon>
      </div>
      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item @click="handleNavigate('profile')">个人中心</el-dropdown-item>
          <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </div>
</header>

    <main class="main-content">
      <!-- 2. 左侧栏布局 -->
      <section class="left-panel">
        <el-card class="notice-card" shadow="hover">
          <template #header><div class="card-header"><el-icon><Notification /></el-icon>使用须知</div></template>
          <div class="notice-list">
            <p v-if="user.role === 'STUDENT'">· 您的申请：导师审核后管理员审核</p>
            <p v-if="user.role === 'TEACHER'">· 您的申请：管理员直接审核</p>
            <p v-if="user.role === 'EXTERNAL'">· 您的申请：管理员审核后实验室负责人终审</p>
            <p>1. 提前 1-7 天预约，单位 2 小时</p>
            <p>2. 学生需提前与指导教师沟通确认</p>
          </div>
        </el-card>

        <div class="side-menu">
          <!-- 所有角色均可见 -->
          <div class="menu-item" @click="handleNavigate('device-query')">
            <el-icon><Search /></el-icon> 可用设备查询
          </div>
          <!-- 只有教师 (teacher) 才能看到学生管理 -->
          <div v-if="user.role === 'TEACHER'" class="menu-item teacher-exclusive-btn" @click="openStudentManager">
            <el-icon><UserFilled /></el-icon> 我维护的学生名单
          </div>

          <!-- 通用管理权限（管理员、负责人可见） -->
          <div v-if="isStaff" class="menu-item manage-btn" @click="handleNavigate('device-manage')">
            <el-icon><Setting /></el-icon> 设备信息维护
          </div>
          <!-- 所有角色均可见 -->
          <div class="menu-item" @click="handleNavigate('order-status')">
            <el-icon><List /></el-icon> 预约单状态查询
          </div>
        </div>
      </section>

      <!-- 3. 右侧主功能区 -->
      <section class="right-panel">
        <div v-if="canFillOrder" class="action-card apply-card" @click="handleNavigate('order-fill')">
          <el-icon class="action-icon"><Edit /></el-icon>
          <h3>预约信息单填写</h3>
          <p>提交设备借用申请</p>
        </div>

        <!-- 通用管理权限：审批 -->
        <div v-if="canApprove" class="action-card approve-card" @click="handleNavigate('order-approve')">
          <el-icon class="action-icon"><Checked /></el-icon>
          <h3>预约信息单审批</h3>
          <p v-if="user.role === 'TEACHER'">审批学生申请</p>
          <p v-else-if="user.role === 'ADMIN'">管理员审批</p>
          <p v-else-if="user.role === 'LEADER'">实验室最终外借审批</p>
          <p>待处理：<span class="count">3</span> 份</p>
        </div>
        
        <div v-else class="action-card disabled-card">
          <el-icon class="action-icon"><Lock /></el-icon>
          <h3>预约单审批</h3>
          <p>{{ roleName }}暂无审批权限</p>
        </div>
        <!-- 针对管理员/负责人的提示占位（因为他们不能填单，保证界面美观） -->
        <div v-if="!canFillOrder" class="action-card info-card" @click="handleNavigate('device-manage')">
          <el-icon class="action-icon"><Platform /></el-icon>
          <h3>设备管理维护</h3>
          <p>您具有管理实验设备的权限</p>
        </div>




      </section>
    </main>

    <!-- 【功能组件】学生管理弹窗 -->
    <el-dialog v-model="studentDialogVisible" title="学生信息批量管理" width="850px" destroy-on-close>
      <div class="dialog-header-actions">
        <el-upload
          action="#"
          :auto-upload="false"
          :on-change="handleFileUpload"
          :show-file-list="false"
        >
          <el-button type="success" :icon="Upload">批量从 Excel 导入学生</el-button>
        </el-upload>
        <el-button plain @click="templateDownload">下载导入模版</el-button>
      </div>

      <el-table :data="studentData" style="width: 100%; margin-top: 20px" stripe>
        <el-table-column prop="stuId" label="学号" width="160" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="major" label="专业班级" />
        <el-table-column label="操作" width="100">
          <template #default>

            <el-button link type="danger">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-placeholder">共 {{ studentData.length }} 名学生</div>
    </el-dialog>

    



  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeMount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import * as XLSX from 'xlsx'
import { Upload, UserFilled, Search, List, Setting, Edit, Checked, Lock, Notification, Platform, Bell } from '@element-plus/icons-vue'
import { userApi } from '@/api/user'
const router = useRouter()
// --- 权限判定 ---
const user = ref({})
const roleName = ref()
// 通用管理员判定（管理员、负责人）
const canApprove = computed(() => ['ADMIN', 'LEADER','TEACHER'].includes(user.value.role))
// 权限：是否可以填写申请单 (学生、教师、校外人员)
const canFillOrder = computed(() => {
  return ['STUDENT', 'TEACHER', 'EXTERNAL'].includes(user.value.role)
})
const studentDialogVisible = ref(false)
const studentData = ref([])


onBeforeMount(() => {
  const saved = localStorage.getItem('user')
  if (saved) user.value = JSON.parse(saved)
  console.log(user.value.role)
  roleName.value = computed(() => {
  const names = { STUDENT: '学生', 
  EXTERNAL: '校外人员', 
  TEACHER: '教师', 
  ADMIN: '设备管理员', 
  LEADER: '实验室负责人' }
  return names[user.value.role] || '访客'
})
  getSubuser()
})
const templateDownload = () => {
  const templateData = [
    {
      "name": "张三", "stuId": "20230001", "major": "计算机2301", "role": "STUDENT"
    }
  ]
  const ws = XLSX.utils.json_to_sheet(templateData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, "学生导入模板")
  XLSX.writeFile(wb, "学生名单导入模板.xlsx")
  ElMessage.success("模板下载成功，请按格式填写")
}
const getSubuser = async () =>{
    try {
      const response = await userApi.getSubUser(user.value.id);
      if (response) {
        // 【关键】先清空旧数据，再重新填充
        studentData.value = []; 
        for(const res of response) {
          studentData.value.push({
            name: res.username,
            stuId: res.StuId,
            major: res.major,
          }) 
        }
      }
    } catch (error) {
      console.error("获取学生列表失败:", error)
    }
}

// --- 教师专属功能：学生名单管理 ---


const openStudentManager = () => {
  studentDialogVisible.value = true
}


const handleFileUpload = async (file) => {
  try {
    // 1. 检查文件类型
    const fileTypes = ['.xlsx', '.xls']
    const fileExtension = file.name.substring(file.name.lastIndexOf('.')).toLowerCase()
    if (!fileTypes.includes(fileExtension)) {
      ElMessage.error('请上传 Excel 文件（.xlsx 或 .xls 格式）')
      return
    }

    // 2. 读取 Excel
    const excelRawRes = await readExcelFile(file.raw)
    
    // 3. 解析学生列表
    const studentList = parseExcelData(excelRawRes)
    

    const existingIds=studentData.value.map(s => String(s.stuId))

    const newStudents = studentList.filter(s => {
      const isDuplicate = existingIds.includes(String(s.stuId))
      if (isDuplicate) {
        console.warn(`跳过重复学号: ${s.stuId}`)
      }
      return !isDuplicate
    })

    if (newStudents.length === 0) {
      return ElMessage.warning('文件中的学生已全部存在，无需重复导入')
    }
    // 4. 获取教师ID
    const tId = Number(user.value.id)

    // 调试日志 (确认参数)
    console.log("准备发送给后端的学生列表:", studentList)
    console.log("准备发送给后端的教师ID:", tId)

    // 5. 调用接口
    
    const res = await userApi.importUsers(studentList, tId)
    
    // 6. 成功处理
    ElMessage.success('学生信息导入成功！')
    studentDialogVisible.value = false
    
    // 7. 刷新列表
    await getSubuser() 

  } catch (error) {
    console.error("捕捉到错误对象:", error)
    ElMessage.error('导入失败：' + (error.message || '未知错误'))
  }
}

// 读取Excel文件
const readExcelFile = (file) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    
    reader.onload = (e) => {
      try {
        const data = new Uint8Array(e.target.result)
        const workbook = XLSX.read(data, { type: 'array' })
        const firstSheet = workbook.Sheets[workbook.SheetNames[0]]
        const jsonData = XLSX.utils.sheet_to_json(firstSheet)
        resolve(jsonData)
      } catch (error) {
        reject(error)
      }
    }
    
    reader.onerror = () => reject(new Error('文件读取失败'))
    reader.readAsArrayBuffer(file)
  })
}





// 解析Excel数据
const parseExcelData = (data) => {
  // 根据你的Excel表头结构进行调整
  return data.map(row => ({
    name: String(row['name']),
    stuId: String(row['stuId']),
    major: String(row['major']),
    role: row['role']||'STUDENT'  // 默认角色为 STUDENT
  }))
}

const handleLogout = ()=>{
  localStorage.removeItem("user");
  user.value = null
  router.push("/Log")
  ElMessage.success("账号已退出！")
}

const handleNavigate=(path)=>{
  if(path==='device-manage')
    {
      router.push({name:'DeviceManage'});
    }
  else if(path==='profile')
  {
    router.push({name:'Profile'});
  }
  else{
    ElMessage.info(`模块 ${path} 正在集成中...`);
  }
}


</script>

<style scoped>
.dashboard-wrapper 
{
  display:flex;
  flex-direction: column;
  justify-content: center; 
  min-height: 100vh; 
  background-color: #f6f8fb;
  width:100vw; 
  color:#2c3e50
}
/* 顶部导航整体 */
.top-nav {
  display: flex;
  justify-content: space-between;
  align-items: center; 
  padding: 0 40px;
  height: 64px;
  background: #fff;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  position: fixed; 
  top: 0;
  min-width: 100vw;
  z-index: 100;
}
.logo-area { display: flex; align-items: center; gap: 10px; color: #409EFF; font-weight: bold; }
.role-tag {
  font-size: 13px;
  font-weight: 500;
  color: #409EFF;
  background: #ecf5ff;
  padding: 2px 10px;
  border-radius: 4px;
  border: 1px solid #d9ecff;
  line-height: 1.4; 
}
.main-content { 
  display: flex; 
  gap: 30px; 
  padding: 30px 40px; 
  max-width: 80%; 
  margin: 0 auto; 
  width: 100%;
}
.left-panel { width: 340px; display: flex; flex-direction: column; gap: 20px; }
.side-menu { display: flex; flex-direction: column; gap: 15px; }

.menu-item { background: #fff; padding: 18px; border-radius: 10px; display: flex; align-items: center; gap: 12px; font-weight: 600; cursor: pointer; transition: 0.3s; }
.menu-item:hover { transform: translateX(5px); color: #409EFF; }

/* 教师专属按钮样式 */
.teacher-exclusive-btn { border-left: 5px solid #67C23A; color: #67C23A; background: #f0f9eb; }
.manage-btn { border-left: 5px solid #409EFF; }

.right-panel { flex: 1; display: grid; grid-template-columns: 1fr 1fr; gap: 25px; }
.action-card { background: #fff; border-radius: 20px; padding: 40px; display: flex; flex-direction: column; align-items: center; justify-content: center; cursor: pointer; transition: 0.3s; box-shadow: 0 4px 15px rgba(0,0,0,0.05); }
.action-icon { font-size: 50px; margin-bottom: 20px; color: #409EFF; }
.approve-card .action-icon { color: #67C23A; }
.action-card:hover { transform: translateY(-5px); }
.disabled-card { opacity: 0.6; cursor: not-allowed; }

.dialog-header-actions { display: flex; gap: 15px; align-items: center; }
.pagination-placeholder { margin-top: 15px; color: #999; font-size: 13px; text-align: right; }
</style>