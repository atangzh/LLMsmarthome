<template>
  <div class="dashboard">
    <h2>仪表盘</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <template #header>设备总数</template>
          <div class="stat-number">{{ deviceStore.devices.length }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>在线设备</template>
          <div class="stat-number">{{ onlineDevices }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>运行中</template>
          <div class="stat-number">{{ runningDevices }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <template #header>MQTT 状态</template>
          <div class="stat-number">
            <el-tag :type="mqttStore.isConnected ? 'success' : 'danger'">
              {{ mqttStore.isConnected ? '已连接' : '未连接' }}
            </el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="device-list-card" style="margin-top: 20px;">
      <template #header>设备列表</template>
      <el-table :data="deviceStore.devices" style="width: 100%">
        <el-table-column prop="id" label="设备ID" width="120" />
        <el-table-column prop="name" label="设备名称" width="150" />
        <el-table-column prop="type" label="类型" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'on' ? 'success' : 'info'">
              {{ row.status === 'on' ? '开启' : '关闭' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isRunning" label="仿真状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.isRunning ? 'success' : 'warning'">
              {{ row.isRunning ? '运行中' : '已停止' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button size="small" @click="viewDevice(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useDeviceStore } from '@/stores/device'
import { useMqttStore } from '@/stores/mqtt'
import type { Device } from '@/types/device'

const router = useRouter()
const deviceStore = useDeviceStore()
const mqttStore = useMqttStore()

const onlineDevices = computed(() => 
  deviceStore.devices.filter(d => d.status === 'on').length
)

const runningDevices = computed(() => 
  deviceStore.devices.filter(d => d.isRunning).length
)

const viewDevice = (device: Device) => {
  deviceStore.selectDevice(device)
  router.push('/device-control')
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  text-align: center;
  padding: 20px 0;
}
</style>
