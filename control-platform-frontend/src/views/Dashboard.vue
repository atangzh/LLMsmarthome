<template>
  <div class="dashboard-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon><Monitor /></el-icon>
            <span>设备监控仪表板</span>
          </div>
          <div class="header-right">
            <el-button type="success" size="small" @click="goToVoiceControl">
              <el-icon><Microphone /></el-icon>
              语音控制
            </el-button>
            <el-button type="primary" size="small" @click="goToDirectControl">
              <el-icon><Operation /></el-icon>
              直接控制
            </el-button>
            <span class="user-info">{{ user?.fullName || user?.username }}</span>
            <el-button type="danger" size="small" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              退出
            </el-button>
          </div>
        </div>
      </template>

      <div class="dashboard-content">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <el-statistic title="设备总数" :value="deviceStats.totalDevices">
                <template #prefix>
                  <el-icon :size="20"><Monitor /></el-icon>
                </template>
              </el-statistic>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <el-statistic title="在线设备" :value="deviceStats.onlineDevices">
                <template #prefix>
                  <el-icon :size="20" color="#67C23A"><CircleCheck /></el-icon>
                </template>
              </el-statistic>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <el-statistic title="今日操作" :value="deviceStats.todayOperations">
                <template #prefix>
                  <el-icon :size="20" color="#409EFF"><Operation /></el-icon>
                </template>
              </el-statistic>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <el-statistic title="活跃用户" :value="deviceStats.activeUsers">
                <template #prefix>
                  <el-icon :size="20" color="#E6A23C"><User /></el-icon>
                </template>
              </el-statistic>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px">
          <el-col :span="12">
            <el-card>
              <template #header>
                <div class="card-header-small">
                  <span>设备状态</span>
                  <el-button size="small" @click="refreshDevices">
                    <el-icon><Refresh /></el-icon>
                    刷新
                  </el-button>
                </div>
              </template>

              <el-table :data="devices" stripe style="width: 100%">
                <el-table-column prop="deviceName" label="设备名称" />
                <el-table-column prop="status" label="状态">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)">
                      {{ getStatusText(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="type" label="类型" />
                <el-table-column label="操作">
                  <template #default="{ row }">
                    <el-button size="small" @click="viewDeviceDetails(row)">
                      查看
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card>
              <template #header>
                <div class="card-header-small">
                  <span>最近操作日志</span>
                  <el-button size="small" @click="refreshLogs">
                    <el-icon><Refresh /></el-icon>
                    刷新
                  </el-button>
                </div>
              </template>

              <el-table :data="recentLogs" stripe style="width: 100%">
                <el-table-column prop="deviceName" label="设备" width="120" />
                <el-table-column prop="action" label="操作" width="100" />
                <el-table-column prop="username" label="用户" width="80" />
                <el-table-column prop="result" label="结果" width="80">
                  <template #default="{ row }">
                    <el-tag :type="row.result === 'success' ? 'success' : 'danger'" size="small">
                      {{ row.result === 'success' ? '成功' : '失败' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createdAt" label="时间" />
              </el-table>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px">
          <el-col :span="24">
            <el-card>
              <template #header>
                <div class="card-header-small">
                  <span>用户活动记录</span>
                  <el-button size="small" @click="refreshActivities">
                    <el-icon><Refresh /></el-icon>
                    刷新
                  </el-button>
                </div>
              </template>

              <el-table :data="userActivities" stripe style="width: 100%">
                <el-table-column prop="username" label="用户" width="100" />
                <el-table-column prop="activityType" label="活动类型" width="120">
                  <template #default="{ row }">
                    <el-tag size="small">{{ getActivityTypeText(row.activityType) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="activityDescription" label="描述" />
                <el-table-column prop="createdAt" label="时间" width="180" />
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { voiceControlApi } from '@/api/voice'
import { logout } from '@/api/auth'
import api from '@/api/auth'

const router = useRouter()
const user = ref<any>(null)

const { Monitor, CircleCheck, Operation, User, Refresh, Microphone, SwitchButton } = ElementPlusIconsVue

interface Device {
  deviceId: string
  deviceName: string
  status: string
  type: string
  properties?: any
}

interface DeviceLog {
  deviceName: string
  action: string
  username: string
  result: string
  createdAt: string
}

interface UserActivity {
  username: string
  activityType: string
  activityDescription: string
  createdAt: string
}

const devices = ref<Device[]>([])
const recentLogs = ref<DeviceLog[]>([])
const userActivities = ref<UserActivity[]>([])

const deviceStats = ref({
  totalDevices: 0,
  onlineDevices: 0,
  todayOperations: 0,
  activeUsers: 0
})

onMounted(async () => {
  await loadUserInfo()
  await loadDashboardData()
})

const loadUserInfo = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
  } else {
    ElMessage.error('未登录，请先登录')
    router.push('/login')
  }
}

const handleLogout = () => {
  logout()
}

const goToVoiceControl = () => {
  router.push('/voice')
}

const goToDirectControl = () => {
  router.push('/control')
}

const loadDashboardData = async () => {
  try {
    await Promise.all([
      loadDevices(),
      loadRecentLogs(),
      loadUserActivities()
    ])
    updateStats()
  } catch (error) {
    console.error('加载仪表板数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

const loadDevices = async () => {
  try {
    const userId = user.value?.id
    if (!userId) {
      console.error('用户ID不存在')
      return
    }
    const response = await api.get(`/devices/user/${userId}`)
    devices.value = (response?.data || []).map((d: any) => ({
      deviceId: d.id,
      deviceName: d.name,
      status: d.status,
      type: d.type || 'unknown',
      properties: d.properties
    }))
  } catch (error) {
    console.error('加载设备列表失败:', error)
  }
}

const loadRecentLogs = async () => {
  try {
    const response = await api.get('/logs/device/recent?limit=10')
    recentLogs.value = response?.data || []
  } catch (error) {
    console.error('加载操作日志失败:', error)
  }
}

const loadUserActivities = async () => {
  try {
    const response = await api.get('/logs/activity/recent?limit=10')
    userActivities.value = response?.data || []
  } catch (error) {
    console.error('加载用户活动失败:', error)
  }
}

const updateStats = () => {
  deviceStats.value.totalDevices = devices.value.length
  deviceStats.value.onlineDevices = devices.value.filter(d => d.status === 'on').length
  deviceStats.value.todayOperations = recentLogs.value.length
  deviceStats.value.activeUsers = new Set(userActivities.value.map(a => a.username)).size
}

const refreshDevices = async () => {
  await loadDevices()
  updateStats()
  ElMessage.success('设备列表已刷新')
}

const refreshLogs = async () => {
  await loadRecentLogs()
  updateStats()
  ElMessage.success('操作日志已刷新')
}

const refreshActivities = async () => {
  await loadUserActivities()
  updateStats()
  ElMessage.success('用户活动已刷新')
}

const viewDeviceDetails = (device: Device) => {
  ElMessage.info(`查看设备详情: ${device.deviceName}`)
}

const getStatusType = (status: string) => {
  switch (status) {
    case 'on': return 'success'
    case 'off': return 'info'
    case 'error': return 'danger'
    default: return 'warning'
  }
}

const getStatusText = (status: string) => {
  switch (status) {
    case 'on': return '开启'
    case 'off': return '关闭'
    case 'error': return '故障'
    default: return '未知'
  }
}

const getActivityTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    'LOGIN': '登录',
    'LOGOUT': '登出',
    'DEVICE_CONTROL': '设备控制',
    'SCENE_EXECUTION': '场景执行',
    'VOICE_COMMAND': '语音指令',
    'USER_REGISTRATION': '用户注册'
  }
  return typeMap[type] || type
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.main-card {
  min-height: calc(100vh - 40px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  font-size: 14px;
  color: #666;
}

.card-header-small {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

.dashboard-content {
  padding: 10px 0;
}

.stat-card {
  text-align: center;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

:deep(.el-statistic__head) {
  font-size: 14px;
  color: #666;
}

:deep(.el-statistic__number) {
  font-size: 32px;
  font-weight: bold;
  color: #409EFF;
}
</style>