<template>
  <div class="simulator-container">
    <!-- 左侧设备库 -->
    <div class="device-library">
      <div class="library-header">
        <h3>设备库</h3>
        <el-button size="small" @click="clearAll" type="danger" plain>清空画布</el-button>
      </div>
      
      <el-collapse v-model="activeCategories" class="device-categories">
        <!-- 照明系统 -->
        <el-collapse-item title="💡 照明与氛围" name="lighting">
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'ceiling_light')">
            <span class="device-icon">💡</span>
            <span>智能顶灯</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'light_strip')">
            <span class="device-icon">🌈</span>
            <span>智能灯带</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'desk_lamp')">
            <span class="device-icon">🔦</span>
            <span>智能台灯</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'curtain')">
            <span class="device-icon">🪟</span>
            <span>智能窗帘</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'window_tint')">
            <span class="device-icon">🪟</span>
            <span>智能变色玻璃</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'sleep_aid_lamp')">
            <span class="device-icon">🌙</span>
            <span>智能床头呼吸灯</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'floor_strip')">
            <span class="device-icon">💡</span>
            <span>智能感应踢脚灯</span>
          </div>
        </el-collapse-item>

        <!-- 环境系统 -->
        <el-collapse-item title="🌡️ 环境与气候" name="environment">
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'air_conditioner')">
            <span class="device-icon">❄️</span>
            <span>智能空调</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'air_purifier')">
            <span class="device-icon">🌬️</span>
            <span>空气净化器</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'humidifier')">
            <span class="device-icon">💧</span>
            <span>加湿器</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'heater')">
            <span class="device-icon">🔥</span>
            <span>电暖器</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'window_actuator')">
            <span class="device-icon">🪟</span>
            <span>智能窗户开合器</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'air_monitor')">
            <span class="device-icon">📊</span>
            <span>空气质量监测仪</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'towel_heater')">
            <span class="device-icon">🧖</span>
            <span>智能毛巾加热架</span>
          </div>
        </el-collapse-item>

        <!-- 安全系统 -->
        <el-collapse-item title="🔒 安全与防护" name="security">
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'smart_lock')">
            <span class="device-icon">🔐</span>
            <span>智能门锁</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'camera')">
            <span class="device-icon">📹</span>
            <span>智能摄像头</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'smoke_detector')">
            <span class="device-icon">🚨</span>
            <span>烟雾探测器</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'motion_sensor')">
            <span class="device-icon">👁️</span>
            <span>人体感应器</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'smart_doorbell')">
            <span class="device-icon">🔔</span>
            <span>智能可视门铃</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'smart_safe')">
            <span class="device-icon">🔒</span>
            <span>智能保险箱</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'vibration_sensor')">
            <span class="device-icon">📳</span>
            <span>震动传感器</span>
          </div>
        </el-collapse-item>

        <!-- 厨卫系统 -->
        <el-collapse-item title="🍳 厨电与卫浴" name="kitchen">
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'refrigerator')">
            <span class="device-icon">🧊</span>
            <span>智能冰箱</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'water_heater')">
            <span class="device-icon">🚿</span>
            <span>热水器</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'washing_machine')">
            <span class="device-icon">🧺</span>
            <span>洗衣机</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'laundry_center')">
            <span class="device-icon">🧺</span>
            <span>智能洗烘一体机</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'smart_oven')">
            <span class="device-icon">🍳</span>
            <span>智能烤箱</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'smart_bathtub')">
            <span class="device-icon">🛁</span>
            <span>智能浴缸</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'coffee_maker')">
            <span class="device-icon">☕</span>
            <span>智能咖啡机</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'smart_toilet')">
            <span class="device-icon">🚽</span>
            <span>智能马桶</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'smart_mirror')">
            <span class="device-icon">🪞</span>
            <span>智能魔镜</span>
          </div>
        </el-collapse-item>

        <!-- 影音系统 -->
        <el-collapse-item title="📺 影音娱乐" name="multimedia">
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'tv')">
            <span class="device-icon">📺</span>
            <span>智能电视</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'speaker')">
            <span class="device-icon">🔊</span>
            <span>智能音箱</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'projector_screen')">
            <span class="device-icon">📽️</span>
            <span>智能投影幕布</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'ambilight')">
            <span class="device-icon">🌈</span>
            <span>智能屏幕氛围灯带</span>
          </div>
          <div class="device-item" draggable="true" @dragstart="onDragStart($event, 'smart_bike')">
            <span class="device-icon">🚴</span>
            <span>智能健身单车</span>
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>

    <!-- 右侧画布区域 -->
    <div class="canvas-area">
      <div class="canvas-toolbar">
        <span class="device-count">画布设备: {{ canvasDevices.length }}</span>
        <el-button-group>
          <el-button size="small" @click="zoomIn">放大</el-button>
          <el-button size="small" @click="zoomOut">缩小</el-button>
          <el-button size="small" @click="resetZoom">重置</el-button>
        </el-button-group>
      </div>
      
      <div 
        ref="canvasContainer" 
        class="canvas-container"
        @drop="onDrop"
        @dragover="onDragOver"
        @dragenter="onDragEnter"
      >
        <v-stage
          ref="stage"
          :config="stageConfig"
          @mousedown="handleStageClick"
        >
          <v-layer>
            <!-- 网格背景 -->
            <v-line
              v-for="i in gridLines"
              :key="`grid-${i}`"
              :config="i"
            />
            
            <!-- 设备节点 -->
            <v-group
              v-for="device in canvasDevices"
              :key="device.id"
              :config="{
                x: device.position?.x ?? 0,
                y: device.position?.y ?? 0,
                draggable: true,
                listening: true
              }"
              @dragend="onDeviceDragEnd(device, $event)"
              @click="selectDevice(device)"
            >
              <!-- 根据设备类型渲染不同的图形 -->
              <template v-if="device.type === 'ceiling_light'">
                <!-- 灯泡 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 30,
                    radius: 20,
                    fill: device.status === 'on' 
                      ? (device.properties?.colorTemp === 'cold' ? '#e3f2fd' 
                        : device.properties?.colorTemp === 'warm' ? '#fff3e0' 
                        : '#ffeb3b')
                      : '#e0e0e0',
                    stroke: '#333',
                    strokeWidth: 2,
                    shadowColor: device.status === 'on' 
                      ? (device.properties?.colorTemp === 'cold' ? '#64b5f6' 
                        : device.properties?.colorTemp === 'warm' ? '#ffb74d' 
                        : '#ffeb3b')
                      : 'transparent',
                    shadowBlur: device.status === 'on' ? (device.properties?.brightness || 100) / 5 : 0,
                    shadowOpacity: 0.8,
                    opacity: device.status === 'on' ? (device.properties?.brightness || 100) / 100 : 1
                  }"
                />
                <!-- 灯座 -->
                <v-rect
                  :config="{
                    x: 30,
                    y: 50,
                    width: 20,
                    height: 15,
                    fill: '#666',
                    cornerRadius: 3
                  }"
                />
              </template>

              <template v-else-if="device.type === 'air_conditioner'">
                <!-- 空调外机主体 - 白色圆角矩形 -->
                <v-rect
                  :config="{
                    x: 10,
                    y: 20,
                    width: 60,
                    height: 35,
                    fill: '#FFFFFF',
                    stroke: '#000000',
                    strokeWidth: 3,
                    cornerRadius: 8
                  }"
                />
                
                <!-- 左上角温度显示区域 -->
                <v-text
                  v-if="device.status === 'on'"
                  :config="{
                    text: `${device.properties?.temp || 25}°`,
                    fontSize: 11,
                    fontStyle: 'bold',
                    x: 15,
                    y: 26,
                    fill: device.properties?.mode === 'heat' ? '#FF5252' : '#2196F3',
                    align: 'left'
                  }"
                />
                
                <!-- 右上角圆形指示灯/按钮 -->
                <v-circle
                  :config="{
                    x: 60,
                    y: 28,
                    radius: 4,
                    fill: device.status === 'on' ? '#4CAF50' : '#E0E0E0',
                    stroke: '#000000',
                    strokeWidth: 2
                  }"
                />
                
                <!-- 中间横条显示屏/通风口 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 32,
                    width: 30,
                    height: 4,
                    fill: '#000000',
                    cornerRadius: 1
                  }"
                />
                
                <!-- 底部出风口格栅 -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 42,
                    width: 50,
                    height: 10,
                    fill: '#F5F5F5',
                    stroke: '#000000',
                    strokeWidth: 2,
                    cornerRadius: 2
                  }"
                />
                
                <!-- 格栅横线 -->
                <v-line
                  :config="{
                    points: [17, 45, 63, 45],
                    stroke: '#000000',
                    strokeWidth: 1.5
                  }"
                />
                <v-line
                  :config="{
                    points: [17, 48, 63, 48],
                    stroke: '#000000',
                    strokeWidth: 1.5
                  }"
                />
                
                <!-- 吹风效果（开启时显示） -->
                <template v-if="device.status === 'on'">
                  <!-- 根据模式确定风线颜色：制冷=蓝色，制热=红色 -->
                  <!-- 风线1 -->
                  <v-line
                    :config="{
                      points: device.properties?.swing 
                        ? [20 + Math.sin(windAnimationOffset / 15) * 5, 55, 18 + Math.sin(windAnimationOffset / 15) * 5, 60, 15 + Math.sin(windAnimationOffset / 15) * 5, 65]
                        : [20, 55, 18, 60, 15, 65],
                      stroke: device.properties?.mode === 'heat' ? '#FF5252' : '#64B5F6',
                      strokeWidth: 2,
                      lineCap: 'round',
                      tension: 0.5,
                      dash: [6, 4],
                      dashOffset: -windAnimationOffset * 0.8,
                      opacity: 0.7
                    }"
                  />
                  <!-- 风线2 -->
                  <v-line
                    :config="{
                      points: device.properties?.swing
                        ? [33 + Math.sin(windAnimationOffset / 15) * 5, 55, 33 + Math.sin(windAnimationOffset / 15) * 5, 65]
                        : [33, 55, 33, 65],
                      stroke: device.properties?.mode === 'heat' ? '#FF5252' : '#64B5F6',
                      strokeWidth: 2,
                      lineCap: 'round',
                      dash: [6, 4],
                      dashOffset: -windAnimationOffset * 0.8 - 3,
                      opacity: 0.7
                    }"
                  />
                  <!-- 风线3 -->
                  <v-line
                    :config="{
                      points: device.properties?.swing
                        ? [46 + Math.sin(windAnimationOffset / 15) * 5, 55, 46 + Math.sin(windAnimationOffset / 15) * 5, 65]
                        : [46, 55, 46, 65],
                      stroke: device.properties?.mode === 'heat' ? '#FF5252' : '#64B5F6',
                      strokeWidth: 2,
                      lineCap: 'round',
                      dash: [6, 4],
                      dashOffset: -windAnimationOffset * 0.8 - 6,
                      opacity: 0.7
                    }"
                  />
                  <!-- 风线4 -->
                  <v-line
                    :config="{
                      points: device.properties?.swing
                        ? [60 + Math.sin(windAnimationOffset / 15) * 5, 55, 62 + Math.sin(windAnimationOffset / 15) * 5, 60, 65 + Math.sin(windAnimationOffset / 15) * 5, 65]
                        : [60, 55, 62, 60, 65, 65],
                      stroke: device.properties?.mode === 'heat' ? '#FF5252' : '#64B5F6',
                      strokeWidth: 2,
                      lineCap: 'round',
                      tension: 0.5,
                      dash: [6, 4],
                      dashOffset: -windAnimationOffset * 0.8 - 9,
                      opacity: 0.7
                    }"
                  />
                </template>
              </template>

              <template v-else-if="device.type === 'refrigerator'">
                <!-- 冰箱主体外框 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 15,
                    width: 40,
                    height: 50,
                    fill: '#d0d0d0',
                    stroke: '#000',
                    strokeWidth: 2.5,
                    cornerRadius: 4
                  }"
                />
                <!-- 顶部显示屏/控制面板 -->
                <v-rect
                  :config="{
                    x: 35,
                    y: 17,
                    width: 8,
                    height: 6,
                    fill: '#000',
                    cornerRadius: [0, 0, 2, 2]
                  }"
                />
                <!-- 左侧冷藏室图标（矩形内有两个横条） -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 28,
                    width: 10,
                    height: 14,
                    fill: '#fff',
                    stroke: '#000',
                    strokeWidth: 1.5,
                    cornerRadius: 1.5
                  }"
                />
                <!-- 冷藏室图标内的横条 -->
                <v-rect
                  :config="{
                    x: 27,
                    y: 32,
                    width: 6,
                    height: 1.5,
                    fill: '#000'
                  }"
                />
                <v-rect
                  :config="{
                    x: 27,
                    y: 37,
                    width: 6,
                    height: 1.5,
                    fill: '#000'
                  }"
                />
                <!-- 中间垂直分隔线（左门） -->
                <v-line
                  :config="{
                    points: [40, 28, 40, 60],
                    stroke: '#000',
                    strokeWidth: 2.5,
                    lineCap: 'round'
                  }"
                />
                <!-- 左门把手（短竖线） -->
                <v-line
                  :config="{
                    points: [37, 35, 37, 48],
                    stroke: '#000',
                    strokeWidth: 2.5,
                    lineCap: 'round'
                  }"
                />
                <!-- 右门把手（竖线） -->
                <v-line
                  :config="{
                    points: [47, 30, 47, 55],
                    stroke: '#000',
                    strokeWidth: 2.5,
                    lineCap: 'round'
                  }"
                />
                <!-- 底部黑色底座 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 60,
                    width: 40,
                    height: 5,
                    fill: '#000',
                    cornerRadius: [0, 0, 4, 4]
                  }"
                />
                <!-- 右下角小突出（类似脚） -->
                <v-rect
                  :config="{
                    x: 56,
                    y: 62,
                    width: 4,
                    height: 3,
                    fill: '#000'
                  }"
                />
                <!-- 状态指示灯（在右上角） -->
                <v-circle
                  :config="{
                    x: 55,
                    y: 20,
                    radius: 1.5,
                    fill: device.status === 'on' ? '#4caf50' : '#999'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'tv'">
                <!-- 电视屏幕 -->
                <v-rect
                  :config="{
                    x: 10,
                    y: 15,
                    width: 60,
                    height: 40,
                    fill: device.status === 'on' ? '#1e88e5' : '#333',
                    stroke: '#222',
                    strokeWidth: 3,
                    cornerRadius: 2
                  }"
                />
                <!-- 电视底座 -->
                <v-rect
                  :config="{
                    x: 30,
                    y: 55,
                    width: 20,
                    height: 8,
                    fill: '#555',
                    cornerRadius: 2
                  }"
                />
                <!-- 开机时的屏幕光效 -->
                <v-rect
                  v-if="device.status === 'on'"
                  :config="{
                    x: 15,
                    y: 20,
                    width: 50,
                    height: 30,
                    fill: '#64b5f6',
                    opacity: 0.3
                  }"
                />
              </template>

              <template v-else-if="device.type === 'curtain'">
                <!-- 窗帘轨道 -->
                <v-rect
                  :config="{
                    x: 10,
                    y: 15,
                    width: 60,
                    height: 5,
                    fill: '#999',
                    cornerRadius: 2
                  }"
                />
                <!-- 左侧窗帘（根据开合百分比移动：0%在中间，100%在左边） -->
                <v-rect
                  :config="{
                    x: 25 - (device.properties?.openPercent || 0) * 0.15,
                    y: 20,
                    width: 15,
                    height: 45,
                    fill: '#ffb74d',
                    stroke: '#f57c00',
                    strokeWidth: 1
                  }"
                />
                <!-- 右侧窗帘（根据开合百分比移动：0%在中间，100%在右边） -->
                <v-rect
                  :config="{
                    x: 40 + (device.properties?.openPercent || 0) * 0.15,
                    y: 20,
                    width: 15,
                    height: 45,
                    fill: '#ffb74d',
                    stroke: '#f57c00',
                    strokeWidth: 1
                  }"
                />
              </template>

              <template v-else-if="device.type === 'coffee_maker'">
                <!-- 咖啡机主体 -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 20,
                    width: 30,
                    height: 35,
                    fill: '#8d6e63',
                    stroke: '#5d4037',
                    strokeWidth: 2,
                    cornerRadius: 3
                  }"
                />
                <!-- 咖啡机顶部水箱 -->
                <v-rect
                  :config="{
                    x: 18,
                    y: 15,
                    width: 24,
                    height: 8,
                    fill: '#a1887f',
                    stroke: '#5d4037',
                    strokeWidth: 1.5,
                    cornerRadius: 2
                  }"
                />
                <!-- 咖啡壶 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 35,
                    width: 20,
                    height: 18,
                    fill: device.status === 'on' ? '#795548' : '#9e9e9e',
                    stroke: '#5d4037',
                    strokeWidth: 1.5,
                    cornerRadius: 2
                  }"
                />
                <!-- 咖啡壶把手 -->
                <v-path
                  :config="{
                    data: 'M 40 38 Q 45 42 40 48',
                    stroke: '#5d4037',
                    strokeWidth: 2,
                    fill: 'none'
                  }"
                />
                <!-- 开机指示灯 -->
                <v-circle
                  :config="{
                    x: 25,
                    y: 28,
                    radius: 3,
                    fill: device.status === 'on' ? '#4caf50' : '#e0e0e0'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'smart_toilet'">
                <!-- 马桶盖 -->
                <v-rect
                  :config="{
                    x: 18,
                    y: 15,
                    width: 24,
                    height: 8,
                    fill: '#f5f5f5',
                    stroke: '#bdbdbd',
                    strokeWidth: 2,
                    cornerRadius: 4
                  }"
                />
                <!-- 马桶座圈 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 23,
                    width: 20,
                    height: 8,
                    fill: '#e0e0e0',
                    stroke: '#bdbdbd',
                    strokeWidth: 2,
                    cornerRadius: 3
                  }"
                />
                <!-- 马桶主体 -->
                <v-rect
                  :config="{
                    x: 22,
                    y: 31,
                    width: 16,
                    height: 25,
                    fill: '#fafafa',
                    stroke: '#bdbdbd',
                    strokeWidth: 2,
                    cornerRadius: 2
                  }"
                />
                <!-- 马桶底座 -->
                <v-rect
                  :config="{
                    x: 18,
                    y: 54,
                    width: 24,
                    height: 6,
                    fill: '#e0e0e0',
                    stroke: '#bdbdbd',
                    strokeWidth: 2,
                    cornerRadius: 2
                  }"
                />
                <!-- 智能控制面板 -->
                <v-rect
                  :config="{
                    x: 40,
                    y: 35,
                    width: 8,
                    height: 12,
                    fill: '#2196f3',
                    stroke: '#1976d2',
                    strokeWidth: 1.5,
                    cornerRadius: 2
                  }"
                />
                <!-- 指示灯 -->
                <v-circle
                  :config="{
                    x: 44,
                    y: 38,
                    radius: 2,
                    fill: device.status === 'on' ? '#4caf50' : '#e0e0e0'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'smart_mirror'">
                <!-- 镜子外框 -->
                <v-rect
                  :config="{
                    x: 10,
                    y: 15,
                    width: 60,
                    height: 45,
                    fill: '#d4af37',
                    stroke: '#b8860b',
                    strokeWidth: 3,
                    cornerRadius: 3
                  }"
                />
                <!-- 镜面 -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 20,
                    width: 50,
                    height: 35,
                    fill: device.status === 'on' ? '#e3f2fd' : '#cfd8dc',
                    stroke: '#90a4ae',
                    strokeWidth: 2,
                    cornerRadius: 2
                  }"
                />
                <!-- 镜面反光效果 -->
                <v-path
                  :config="{
                    data: 'M 18 23 L 25 45 L 20 45 Z',
                    fill: 'rgba(255, 255, 255, 0.4)',
                    opacity: device.status === 'on' ? 0.6 : 0.3
                  }"
                />
                <!-- 智能显示屏区域 -->
                <v-rect
                  v-if="device.status === 'on'"
                  :config="{
                    x: 25,
                    y: 35,
                    width: 30,
                    height: 15,
                    fill: '#263238',
                    cornerRadius: 2,
                    opacity: 0.8
                  }"
                />
                <!-- 显示屏文字 -->
                <v-text
                  v-if="device.status === 'on'"
                  :config="{
                    text: 'SMART',
                    fontSize: 6,
                    fill: '#4fc3f7',
                    x: 28,
                    y: 44
                  }"
                />
                <!-- 触摸按钮 -->
                <v-circle
                  v-if="device.status === 'on'"
                  :config="{
                    x: 58,
                    y: 28,
                    radius: 4,
                    fill: '#4fc3f7',
                    stroke: '#0288d1',
                    strokeWidth: 1.5
                  }"
                />
              </template>

              <template v-else-if="device.type === 'smart_lock'">
                <!-- 门锁主体（黑色外框） -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 15,
                    width: 32,
                    height: 45,
                    fill: '#000',
                    stroke: '#000',
                    strokeWidth: 2,
                    cornerRadius: 2
                  }"
                />
                <!-- 内部面板（白色） -->
                <v-rect
                  :config="{
                    x: 18,
                    y: 18,
                    width: 26,
                    height: 39,
                    fill: '#f5f5f5',
                    cornerRadius: 1
                  }"
                />
                <!-- 显示屏区域（黑色横条） -->
                <v-rect
                  :config="{
                    x: 21,
                    y: 21,
                    width: 20,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <!-- 数字键盘 - 3x3网格 -->
                <!-- 第一行 -->
                <v-rect
                  :config="{
                    x: 22,
                    y: 28,
                    width: 4,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <v-rect
                  :config="{
                    x: 28,
                    y: 28,
                    width: 4,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <v-rect
                  :config="{
                    x: 34,
                    y: 28,
                    width: 4,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <!-- 第二行 -->
                <v-rect
                  :config="{
                    x: 22,
                    y: 34,
                    width: 4,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <v-rect
                  :config="{
                    x: 28,
                    y: 34,
                    width: 4,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <v-rect
                  :config="{
                    x: 34,
                    y: 34,
                    width: 4,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <!-- 第三行 -->
                <v-rect
                  :config="{
                    x: 22,
                    y: 40,
                    width: 4,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <v-rect
                  :config="{
                    x: 28,
                    y: 40,
                    width: 4,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <v-rect
                  :config="{
                    x: 34,
                    y: 40,
                    width: 4,
                    height: 4,
                    fill: '#000',
                    cornerRadius: 0.5
                  }"
                />
                <!-- 门把手 - 圆形部分（外圈黑色） -->
                <v-circle
                  :config="{
                    x: 30,
                    y: 51,
                    radius: 6,
                    fill: '#000',
                    stroke: '#000',
                    strokeWidth: 1.5
                  }"
                />
                <!-- 门把手 - 圆形部分（内圈白色） -->
                <v-circle
                  :config="{
                    x: 30,
                    y: 51,
                    radius: 3.5,
                    fill: '#f5f5f5'
                  }"
                />
                <!-- 门把手 - 横向把手（从圆圈向右延伸） -->
                <v-rect
                  :config="{
                    x: 36,
                    y: 48,
                    width: 22,
                    height: 6,
                    fill: '#000',
                    stroke: '#000',
                    strokeWidth: 1
                  }"
                />
                <!-- 门把手 - 把手末端（白色矩形） -->
                <v-rect
                  :config="{
                    x: 54,
                    y: 50,
                    width: 4,
                    height: 2,
                    fill: '#f5f5f5'
                  }"
                />
                <!-- 状态指示灯（在显示屏内右侧） -->
                <v-circle
                  :config="{
                    x: 38,
                    y: 23,
                    radius: 1.2,
                    fill: device.status === 'on' ? '#4caf50' : '#f44336'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'camera'">
                <!-- 摄像头底座 -->
                <v-rect
                  :config="{
                    x: 30,
                    y: 50,
                    width: 20,
                    height: 15,
                    fill: '#424242',
                    cornerRadius: 3
                  }"
                />
                <!-- 摄像头主体（可旋转） -->
                <v-group
                  :config="{
                    x: 40,
                    y: 35,
                    rotation: device.properties?.panAngle || 0,
                    offsetX: 0,
                    offsetY: 0
                  }"
                >
                  <!-- 摄像头球体 -->
                  <v-circle
                    :config="{
                      x: 0,
                      y: 0,
                      radius: 15,
                      fill: '#616161',
                      stroke: '#424242',
                      strokeWidth: 2
                    }"
                  />
                  <!-- 镜头（隐私模式时显示为黑色，否则根据状态显示） -->
                  <v-circle
                    :config="{
                      x: 0,
                      y: 0,
                      radius: 8,
                      fill: device.properties?.privacyMode 
                        ? '#000000' 
                        : (device.status === 'on' ? '#1e88e5' : '#333')
                    }"
                  />
                  <!-- 隐私模式遮罩 -->
                  <v-rect
                    v-if="device.properties?.privacyMode"
                    :config="{
                      x: -4,
                      y: -4,
                      width: 8,
                      height: 8,
                      fill: '#000000',
                      opacity: 0.8
                    }"
                  />
                  <!-- 录制指示灯（录像时显示红色，隐私模式时不显示） -->
                  <v-circle
                    v-if="device.status === 'on' && device.properties?.recording && !device.properties?.privacyMode"
                    :config="{
                      x: 12,
                      y: -10,
                      radius: 3,
                      fill: '#f44336'
                    }"
                  />
                  <!-- 移动侦测指示灯（开启时显示绿色） -->
                  <v-circle
                    v-if="device.status === 'on' && device.properties?.motionDetection && !device.properties?.privacyMode"
                    :config="{
                      x: -12,
                      y: -10,
                      radius: 2,
                      fill: '#4caf50'
                    }"
                  />
                </v-group>
              </template>

              <template v-else-if="device.type === 'speaker'">
                <!-- 音箱主体 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 20,
                    width: 30,
                    height: 45,
                    fill: '#424242',
                    stroke: '#212121',
                    strokeWidth: 2,
                    cornerRadius: 8
                  }"
                />
                <!-- 扬声器网格 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 35,
                    radius: 10,
                    stroke: '#757575',
                    strokeWidth: 1
                  }"
                />
                <v-circle
                  :config="{
                    x: 40,
                    y: 35,
                    radius: 7,
                    stroke: '#757575',
                    strokeWidth: 1
                  }"
                />
                <!-- 状态灯 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 55,
                    radius: 3,
                    fill: device.status === 'on' ? '#4caf50' : '#666'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'light_strip'">
                <!-- 灯带主体 -->
                <v-rect
                  :config="{
                    x: 10,
                    y: 30,
                    width: 60,
                    height: 20,
                    fill: device.status === 'on' ? (device.properties?.color || '#ff6b6b') : '#666',
                    stroke: '#333',
                    strokeWidth: 2,
                    cornerRadius: 10,
                    shadowColor: device.status === 'on' ? (device.properties?.color || '#ff6b6b') : 'transparent',
                    shadowBlur: device.status === 'on' ? 15 : 0,
                    opacity: device.status === 'on' && device.properties?.effect === 'breath' 
                      ? 0.5 + Math.sin(windAnimationOffset / 10) * 0.5 
                      : device.status === 'on' && device.properties?.effect === 'blink'
                      ? (Math.floor(windAnimationOffset / 10) % 2 === 0 ? 1 : 0.3)
                      : 1
                  }"
                />
                <!-- LED灯珠 - 根据不同效果显示 -->
                <template v-if="device.status === 'on'">
                  <!-- 彩虹效果 -->
                  <template v-if="device.properties?.effect === 'rainbow'">
                    <v-circle
                      :config="{
                        x: 20,
                        y: 40,
                        radius: 4,
                        fill: ['#ff5252', '#ffeb3b', '#4caf50', '#2196f3', '#9c27b0'][Math.floor(windAnimationOffset / 10) % 5]
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 30,
                        y: 40,
                        radius: 4,
                        fill: ['#ffeb3b', '#4caf50', '#2196f3', '#9c27b0', '#ff5252'][Math.floor(windAnimationOffset / 10) % 5]
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 40,
                        y: 40,
                        radius: 4,
                        fill: ['#4caf50', '#2196f3', '#9c27b0', '#ff5252', '#ffeb3b'][Math.floor(windAnimationOffset / 10) % 5]
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 50,
                        y: 40,
                        radius: 4,
                        fill: ['#2196f3', '#9c27b0', '#ff5252', '#ffeb3b', '#4caf50'][Math.floor(windAnimationOffset / 10) % 5]
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 60,
                        y: 40,
                        radius: 4,
                        fill: ['#9c27b0', '#ff5252', '#ffeb3b', '#4caf50', '#2196f3'][Math.floor(windAnimationOffset / 10) % 5]
                      }"
                    />
                  </template>
                  <!-- 流水效果 -->
                  <template v-else-if="device.properties?.effect === 'flow'">
                    <v-circle
                      :config="{
                        x: 20,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff',
                        opacity: (windAnimationOffset % 50) < 10 ? 1 : 0.3
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 30,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff',
                        opacity: ((windAnimationOffset + 10) % 50) < 10 ? 1 : 0.3
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 40,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff',
                        opacity: ((windAnimationOffset + 20) % 50) < 10 ? 1 : 0.3
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 50,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff',
                        opacity: ((windAnimationOffset + 30) % 50) < 10 ? 1 : 0.3
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 60,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff',
                        opacity: ((windAnimationOffset + 40) % 50) < 10 ? 1 : 0.3
                      }"
                    />
                  </template>
                  <!-- 静态、呼吸、闪烁效果 -->
                  <template v-else>
                    <v-circle
                      :config="{
                        x: 20,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff'
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 30,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff'
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 40,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff'
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 50,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff'
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 60,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.color || '#ffffff'
                      }"
                    />
                  </template>
                </template>
                <!-- 关闭状态 -->
                <template v-else>
                  <v-circle v-for="i in 5" :key="i" :config="{ x: 10 + i * 10, y: 40, radius: 4, fill: '#444' }" />
                </template>
              </template>

              <template v-else-if="device.type === 'desk_lamp'">
                <!-- 灯座 -->
                <v-rect
                  :config="{
                    x: 30,
                    y: 55,
                    width: 20,
                    height: 8,
                    fill: '#666',
                    cornerRadius: 2
                  }"
                />
                <!-- 灯杆 -->
                <v-rect
                  :config="{
                    x: 38,
                    y: 40,
                    width: 4,
                    height: 15,
                    fill: '#888'
                  }"
                />
                <!-- 灯罩（梯形 - 上窄下宽，根据模式改变颜色） -->
                <v-line
                  :config="{
                    points: [32, 20, 48, 20, 55, 40, 25, 40],
                    stroke: '#555',
                    strokeWidth: 2,
                    lineCap: 'round',
                    lineJoin: 'round',
                    fill: device.status === 'on' 
                      ? (device.properties?.mode === 'reading' ? '#fff9c4'
                        : device.properties?.mode === 'computer' ? '#e3f2fd'
                        : device.properties?.mode === 'night' ? '#ffe0b2'
                        : '#fff9c4')
                      : '#999',
                    closed: true,
                    opacity: device.status === 'on' ? (device.properties?.brightness || 100) / 100 : 1
                  }"
                />
                <!-- 光晕（根据模式和亮度变化） -->
                <v-circle
                  v-if="device.status === 'on'"
                  :config="{
                    x: 40,
                    y: 30,
                    radius: 18,
                    fill: device.properties?.mode === 'reading' ? '#ffeb3b'
                      : device.properties?.mode === 'computer' ? '#64b5f6'
                      : device.properties?.mode === 'night' ? '#ffb74d'
                      : '#ffeb3b',
                    opacity: 0.3 * ((device.properties?.brightness || 100) / 100)
                  }"
                />
              </template>

              <template v-else-if="device.type === 'air_purifier'">
                <!-- 净化器主体 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 15,
                    width: 40,
                    height: 50,
                    fill: '#f5f5f5',
                    stroke: '#333',
                    strokeWidth: 2,
                    cornerRadius: 8
                  }"
                />
                <!-- 出风口 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 20,
                    width: 30,
                    height: 15,
                    fill: '#424242',
                    cornerRadius: 3
                  }"
                />
                <!-- 状态显示 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 50,
                    radius: 8,
                    fill: device.status === 'on' ? '#4caf50' : '#999',
                    stroke: '#333',
                    strokeWidth: 1
                  }"
                />
                <!-- 风流动画（开启时显示） -->
                <template v-if="device.status === 'on'">
                  <!-- 底部吸入的空气（3条线从下往上） -->
                  <v-line
                    :config="{
                      points: [30, 65 - (windAnimationOffset % 20), 30, 55 - (windAnimationOffset % 20)],
                      stroke: '#90caf9',
                      strokeWidth: 2,
                      lineCap: 'round',
                      opacity: 0.6
                    }"
                  />
                  <v-line
                    :config="{
                      points: [40, 65 - ((windAnimationOffset + 7) % 20), 40, 55 - ((windAnimationOffset + 7) % 20)],
                      stroke: '#90caf9',
                      strokeWidth: 2,
                      lineCap: 'round',
                      opacity: 0.6
                    }"
                  />
                  <v-line
                    :config="{
                      points: [50, 65 - ((windAnimationOffset + 14) % 20), 50, 55 - ((windAnimationOffset + 14) % 20)],
                      stroke: '#90caf9',
                      strokeWidth: 2,
                      lineCap: 'round',
                      opacity: 0.6
                    }"
                  />
                  <!-- 顶部吹出的空气（3条线从出风口往上） -->
                  <v-line
                    :config="{
                      points: [30, 20 - (windAnimationOffset % 15), 30, 10 - (windAnimationOffset % 15)],
                      stroke: '#4caf50',
                      strokeWidth: 2,
                      lineCap: 'round',
                      opacity: 0.7
                    }"
                  />
                  <v-line
                    :config="{
                      points: [40, 20 - ((windAnimationOffset + 5) % 15), 40, 10 - ((windAnimationOffset + 5) % 15)],
                      stroke: '#4caf50',
                      strokeWidth: 2,
                      lineCap: 'round',
                      opacity: 0.7
                    }"
                  />
                  <v-line
                    :config="{
                      points: [50, 20 - ((windAnimationOffset + 10) % 15), 50, 10 - ((windAnimationOffset + 10) % 15)],
                      stroke: '#4caf50',
                      strokeWidth: 2,
                      lineCap: 'round',
                      opacity: 0.7
                    }"
                  />
                </template>
              </template>

              <template v-else-if="device.type === 'humidifier'">
                <!-- 加湿器底座 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 50,
                    width: 40,
                    height: 15,
                    fill: '#ffffff',
                    stroke: '#333',
                    strokeWidth: 2,
                    cornerRadius: 5
                  }"
                />
                <!-- 水箱主体（圆柱形） -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 30,
                    width: 30,
                    height: 25,
                    fill: '#e3f2fd',
                    stroke: '#333',
                    strokeWidth: 2,
                    cornerRadius: 3
                  }"
                />
                <!-- 水箱顶部（椭圆形） -->
                <v-ellipse
                  :config="{
                    x: 40,
                    y: 30,
                    radiusX: 15,
                    radiusY: 5,
                    fill: '#bbdefb',
                    stroke: '#333',
                    strokeWidth: 2
                  }"
                />
                <!-- 水位指示 -->
                <v-rect
                  v-if="device.properties?.waterLevel"
                  :config="{
                    x: 27,
                    y: 55 - (device.properties.waterLevel / 100) * 23,
                    width: 26,
                    height: (device.properties.waterLevel / 100) * 23,
                    fill: '#64b5f6',
                    opacity: 0.4
                  }"
                />
                <!-- 状态指示灯 -->
                <v-circle
                  :config="{
                    x: 50,
                    y: 58,
                    radius: 2,
                    fill: device.status === 'on' ? '#4caf50' : '#999'
                  }"
                />
                <!-- 水雾效果（根据档位显示不同数量和速度） -->
                <template v-if="device.status === 'on'">
                  <!-- 低档：1个水雾，慢速 -->
                  <template v-if="device.properties?.level === 'low'">
                    <v-circle
                      :config="{
                        x: 40,
                        y: 20 - (windAnimationOffset % 15),
                        radius: 3,
                        fill: '#90caf9',
                        opacity: 0.6 - (windAnimationOffset % 15) / 20
                      }"
                    />
                  </template>
                  <!-- 中档：3个水雾，中速（默认） -->
                  <template v-else-if="device.properties?.level === 'medium' || !device.properties?.level">
                    <v-circle
                      :config="{
                        x: 40,
                        y: 20 - (windAnimationOffset % 10),
                        radius: 3,
                        fill: '#90caf9',
                        opacity: 0.6 - (windAnimationOffset % 10) / 15
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 35,
                        y: 25 - ((windAnimationOffset + 5) % 10),
                        radius: 2,
                        fill: '#90caf9',
                        opacity: 0.5 - ((windAnimationOffset + 5) % 10) / 15
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 45,
                        y: 23 - ((windAnimationOffset + 3) % 10),
                        radius: 2,
                        fill: '#90caf9',
                        opacity: 0.5 - ((windAnimationOffset + 3) % 10) / 15
                      }"
                    />
                  </template>
                  <!-- 高档：5个水雾，快速 -->
                  <template v-else-if="device.properties?.level === 'high'">
                    <v-circle
                      :config="{
                        x: 40,
                        y: 20 - (windAnimationOffset % 8),
                        radius: 4,
                        fill: '#90caf9',
                        opacity: 0.7 - (windAnimationOffset % 8) / 12
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 35,
                        y: 25 - ((windAnimationOffset + 3) % 8),
                        radius: 3,
                        fill: '#90caf9',
                        opacity: 0.6 - ((windAnimationOffset + 3) % 8) / 12
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 45,
                        y: 23 - ((windAnimationOffset + 5) % 8),
                        radius: 3,
                        fill: '#90caf9',
                        opacity: 0.6 - ((windAnimationOffset + 5) % 8) / 12
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 32,
                        y: 22 - ((windAnimationOffset + 2) % 8),
                        radius: 2,
                        fill: '#90caf9',
                        opacity: 0.5 - ((windAnimationOffset + 2) % 8) / 12
                      }"
                    />
                    <v-circle
                      :config="{
                        x: 48,
                        y: 24 - ((windAnimationOffset + 6) % 8),
                        radius: 2,
                        fill: '#90caf9',
                        opacity: 0.5 - ((windAnimationOffset + 6) % 8) / 12
                      }"
                    />
                  </template>
                </template>
              </template>

              <template v-else-if="device.type === 'heater'">
                <!-- 电暖器主体 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 20,
                    width: 40,
                    height: 45,
                    fill: '#424242',
                    stroke: '#212121',
                    strokeWidth: 2,
                    cornerRadius: 5
                  }"
                />
                <!-- 加热条 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 30,
                    width: 30,
                    height: 4,
                    fill: device.status === 'on' ? '#ff5722' : '#666',
                    cornerRadius: 2
                  }"
                />
                <v-rect
                  :config="{
                    x: 25,
                    y: 40,
                    width: 30,
                    height: 4,
                    fill: device.status === 'on' ? '#ff5722' : '#666',
                    cornerRadius: 2
                  }"
                />
                <v-rect
                  :config="{
                    x: 25,
                    y: 50,
                    width: 30,
                    height: 4,
                    fill: device.status === 'on' ? '#ff5722' : '#666',
                    cornerRadius: 2
                  }"
                />
                <!-- 热风效果（开启时显示，根据档位变化，向前/向下吹） -->
                <template v-if="device.status === 'on'">
                  <!-- 低档：2条热风线，慢速 -->
                  <template v-if="device.properties?.level === 'low'">
                    <v-line
                      :config="{
                        points: [30, 65, 30, 75 + (windAnimationOffset % 12)],
                        stroke: '#ff9800',
                        strokeWidth: 2,
                        lineCap: 'round',
                        opacity: 0.6 - (windAnimationOffset % 12) / 20
                      }"
                    />
                    <v-line
                      :config="{
                        points: [50, 65, 50, 75 + ((windAnimationOffset + 6) % 12)],
                        stroke: '#ff9800',
                        strokeWidth: 2,
                        lineCap: 'round',
                        opacity: 0.6 - ((windAnimationOffset + 6) % 12) / 20
                      }"
                    />
                  </template>
                  <!-- 中档：3条热风线，中速（默认） -->
                  <template v-else-if="device.properties?.level === 'medium' || !device.properties?.level">
                    <v-line
                      :config="{
                        points: [28, 65, 28, 77 + (windAnimationOffset % 10)],
                        stroke: '#ff9800',
                        strokeWidth: 2.5,
                        lineCap: 'round',
                        opacity: 0.7 - (windAnimationOffset % 10) / 15
                      }"
                    />
                    <v-line
                      :config="{
                        points: [40, 65, 40, 77 + ((windAnimationOffset + 4) % 10)],
                        stroke: '#ff9800',
                        strokeWidth: 2.5,
                        lineCap: 'round',
                        opacity: 0.7 - ((windAnimationOffset + 4) % 10) / 15
                      }"
                    />
                    <v-line
                      :config="{
                        points: [52, 65, 52, 77 + ((windAnimationOffset + 7) % 10)],
                        stroke: '#ff9800',
                        strokeWidth: 2.5,
                        lineCap: 'round',
                        opacity: 0.7 - ((windAnimationOffset + 7) % 10) / 15
                      }"
                    />
                  </template>
                  <!-- 高档：5条热风线，快速 -->
                  <template v-else-if="device.properties?.level === 'high'">
                    <v-line
                      :config="{
                        points: [26, 65, 26, 80 + (windAnimationOffset % 8)],
                        stroke: '#ff5722',
                        strokeWidth: 3,
                        lineCap: 'round',
                        opacity: 0.8 - (windAnimationOffset % 8) / 12
                      }"
                    />
                    <v-line
                      :config="{
                        points: [32, 65, 32, 80 + ((windAnimationOffset + 3) % 8)],
                        stroke: '#ff5722',
                        strokeWidth: 3,
                        lineCap: 'round',
                        opacity: 0.8 - ((windAnimationOffset + 3) % 8) / 12
                      }"
                    />
                    <v-line
                      :config="{
                        points: [40, 65, 40, 80 + ((windAnimationOffset + 5) % 8)],
                        stroke: '#ff5722',
                        strokeWidth: 3,
                        lineCap: 'round',
                        opacity: 0.8 - ((windAnimationOffset + 5) % 8) / 12
                      }"
                    />
                    <v-line
                      :config="{
                        points: [48, 65, 48, 80 + ((windAnimationOffset + 2) % 8)],
                        stroke: '#ff5722',
                        strokeWidth: 3,
                        lineCap: 'round',
                        opacity: 0.8 - ((windAnimationOffset + 2) % 8) / 12
                      }"
                    />
                    <v-line
                      :config="{
                        points: [54, 65, 54, 80 + ((windAnimationOffset + 6) % 8)],
                        stroke: '#ff5722',
                        strokeWidth: 3,
                        lineCap: 'round',
                        opacity: 0.8 - ((windAnimationOffset + 6) % 8) / 12
                      }"
                    />
                  </template>
                </template>
              </template>

              <template v-else-if="device.type === 'smoke_detector'">
                <!-- 主体上部（白色矩形） -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 20,
                    width: 50,
                    height: 25,
                    fill: '#e8eaf6',
                    stroke: '#c5cae9',
                    strokeWidth: 1.5
                  }"
                />
                <!-- 中间通风格栅区域（深色梯形背景） -->
                <v-line
                  :config="{
                    points: [18, 45, 62, 45, 58, 58, 22, 58],
                    fill: '#7986cb',
                    stroke: '#5c6bc0',
                    strokeWidth: 1,
                    closed: true
                  }"
                />
                <!-- 通风格栅（7条均匀分布的倾斜竖线） -->
                <v-line
                  v-for="i in 7"
                  :key="`vent-${i}`"
                  :config="{
                    points: [20 + (i - 1) * 6, 46, 22 + (i - 1) * 5.7, 57],
                    stroke: '#424242',
                    strokeWidth: 3,
                    lineCap: 'butt'
                  }"
                />
                <!-- 中央红色指示灯 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 32,
                    radius: 8,
                    fill: device.status === 'on' ? '#ef5350' : '#e57373',
                    stroke: '#d32f2f',
                    strokeWidth: 1.5,
                    shadowColor: device.status === 'on' ? '#f44336' : 'transparent',
                    shadowBlur: device.status === 'on' ? 8 : 0
                  }"
                />
                <!-- 指示灯高光 -->
                <v-circle
                  :config="{
                    x: 37,
                    y: 29,
                    radius: 3,
                    fill: '#ffcdd2',
                    opacity: 0.6
                  }"
                />
              </template>

              <template v-else-if="device.type === 'motion_sensor'">
                <!-- 传感器主体 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 25,
                    width: 30,
                    height: 30,
                    fill: '#f5f5f5',
                    stroke: '#333',
                    strokeWidth: 2,
                    cornerRadius: 5
                  }"
                />
                <!-- 感应区域 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 40,
                    radius: 8,
                    fill: device.status === 'on' ? '#ff9800' : '#666'
                  }"
                />
                <!-- 感应波纹 -->
                <v-circle
                  v-if="device.status === 'on'"
                  :config="{
                    x: 40,
                    y: 40,
                    radius: 12,
                    stroke: '#ff9800',
                    strokeWidth: 2,
                    opacity: 0.5
                  }"
                />
              </template>

              <template v-else-if="device.type === 'washing_machine'">
                <!-- 洗衣机主体 - 灰色系 -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 15,
                    width: 50,
                    height: 50,
                    fill: '#E0E0E0',
                    stroke: '#757575',
                    strokeWidth: 2,
                    cornerRadius: 5
                  }"
                />
                <!-- 顶部控制面板背景 -->
                <v-rect
                  :config="{
                    x: 18,
                    y: 18,
                    width: 44,
                    height: 8,
                    fill: '#FFFFFF',
                    stroke: '#BDBDBD',
                    strokeWidth: 1,
                    cornerRadius: 2
                  }"
                />
                <!-- 控制面板 - 左侧两个横条按钮 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 20,
                    width: 8,
                    height: 1.5,
                    fill: '#616161',
                    cornerRadius: 0.5
                  }"
                />
                <v-rect
                  :config="{
                    x: 20,
                    y: 23,
                    width: 8,
                    height: 1.5,
                    fill: '#616161',
                    cornerRadius: 0.5
                  }"
                />
                <!-- 中间竖线分隔 -->
                <v-line
                  :config="{
                    points: [30, 20, 30, 24],
                    stroke: '#BDBDBD',
                    strokeWidth: 1.5
                  }"
                />
                <!-- 右侧4个圆形按钮 -->
                <v-circle
                  :config="{
                    x: 35,
                    y: 22,
                    radius: 1.5,
                    fill: device.status === 'on' ? '#4CAF50' : '#9E9E9E'
                  }"
                />
                <v-circle
                  :config="{
                    x: 41,
                    y: 22,
                    radius: 1.5,
                    fill: '#9E9E9E'
                  }"
                />
                <v-circle
                  :config="{
                    x: 47,
                    y: 22,
                    radius: 1.5,
                    fill: '#9E9E9E'
                  }"
                />
                <v-circle
                  :config="{
                    x: 53,
                    y: 22,
                    radius: 1.5,
                    fill: '#9E9E9E'
                  }"
                />
                <!-- 舱门（居中显示） -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 43,
                    radius: 16,
                    fill: device.status === 'on' ? '#90CAF9' : '#616161',
                    stroke: '#757575',
                    strokeWidth: 2.5
                  }"
                />
                <!-- 舱门内圈 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 43,
                    radius: 12,
                    stroke: '#BDBDBD',
                    strokeWidth: 1.5
                  }"
                />
              </template>

              <template v-else-if="device.type === 'water_heater'">
                <!-- 热水器主体（圆角矩形外壳） -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 20,
                    width: 30,
                    height: 40,
                    fill: '#f5f5f5',
                    stroke: '#000',
                    strokeWidth: 2,
                    cornerRadius: 5
                  }"
                />
                <!-- 顶部圆形温度显示 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 30,
                    radius: 6,
                    fill: '#fff',
                    stroke: '#000',
                    strokeWidth: 1.5
                  }"
                />
                <!-- 中间矩形显示屏 -->
                <v-rect
                  :config="{
                    x: 31,
                    y: 40,
                    width: 18,
                    height: 7,
                    fill: '#fff',
                    stroke: '#000',
                    strokeWidth: 1.5,
                    cornerRadius: 1.5
                  }"
                />
                <!-- 底部控制面板区域（深色） -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 52,
                    width: 30,
                    height: 8,
                    fill: '#000',
                    cornerRadius: [0, 0, 3, 3]
                  }"
                />
                <!-- 底部左侧圆形按钮 -->
                <v-circle
                  :config="{
                    x: 31,
                    y: 56,
                    radius: 3,
                    fill: '#fff',
                    stroke: '#000',
                    strokeWidth: 1
                  }"
                />
                <!-- 底部中间3个小圆点 -->
                <v-circle
                  :config="{
                    x: 38,
                    y: 56,
                    radius: 1,
                    fill: '#fff'
                  }"
                />
                <v-circle
                  :config="{
                    x: 41,
                    y: 56,
                    radius: 1,
                    fill: '#fff'
                  }"
                />
                <v-circle
                  :config="{
                    x: 44,
                    y: 56,
                    radius: 1,
                    fill: '#fff'
                  }"
                />
                <!-- 底部右侧圆形按钮 -->
                <v-circle
                  :config="{
                    x: 50,
                    y: 56,
                    radius: 3,
                    fill: '#fff',
                    stroke: '#000',
                    strokeWidth: 1
                  }"
                />
                <!-- 底部左侧连接管 -->
                <v-rect
                  :config="{
                    x: 28,
                    y: 60,
                    width: 4,
                    height: 5,
                    fill: '#000',
                    stroke: '#000',
                    strokeWidth: 0.5
                  }"
                />
                <v-rect
                  :config="{
                    x: 29,
                    y: 65,
                    width: 2,
                    height: 2,
                    fill: '#000'
                  }"
                />
                <!-- 底部右侧连接管 -->
                <v-rect
                  :config="{
                    x: 48,
                    y: 60,
                    width: 4,
                    height: 5,
                    fill: '#000',
                    stroke: '#000',
                    strokeWidth: 0.5
                  }"
                />
                <v-rect
                  :config="{
                    x: 49,
                    y: 65,
                    width: 2,
                    height: 2,
                    fill: '#000'
                  }"
                />
                <!-- 状态指示灯（在右上角） -->
                <v-circle
                  :config="{
                    x: 51,
                    y: 24,
                    radius: 1.5,
                    fill: device.status === 'on' ? '#4caf50' : '#999'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'window_tint'">
                <!-- 智能变色玻璃 -->
                <!-- 玻璃框架 -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 15,
                    width: 50,
                    height: 50,
                    fill: '#424242',
                    stroke: '#212121',
                    strokeWidth: 3,
                    cornerRadius: 2
                  }"
                />
                <!-- 玻璃内部（根据透明度变化） -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 20,
                    width: 40,
                    height: 40,
                    fill: device.status === 'on' 
                      ? ((device.properties?.opacity ?? 0) === 0 ? '#e3f2fd'
                        : (device.properties?.opacity ?? 0) <= 30 ? '#90caf9'
                        : (device.properties?.opacity ?? 0) <= 70 ? '#42a5f5'
                        : '#1976d2')
                      : '#e3f2fd',
                    opacity: device.status === 'on' 
                      ? 0.3 + ((device.properties?.opacity ?? 0) / 150)
                      : 0.9
                  }"
                />
                <!-- 窗格分隔线 -->
                <v-line
                  :config="{
                    points: [40, 20, 40, 60],
                    stroke: '#424242',
                    strokeWidth: 2
                  }"
                />
                <v-line
                  :config="{
                    points: [20, 40, 60, 40],
                    stroke: '#424242',
                    strokeWidth: 2
                  }"
                />
              </template>

              <template v-else-if="device.type === 'sleep_aid_lamp'">
                <!-- 智能床头呼吸灯 -->
                <!-- 灯座 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 55,
                    width: 30,
                    height: 10,
                    fill: '#666',
                    cornerRadius: 5
                  }"
                />
                <!-- 灯体（圆形，呼吸效果） -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 35,
                    radius: 18,
                    fill: device.status === 'on' 
                      ? '#ffb74d'
                      : '#999',
                    opacity: device.status === 'on'
                      ? (device.properties?.brightness ?? 50) / 100 * (0.4 + Math.sin(windAnimationOffset / (device.properties?.rhythm === 'Slow' ? 15 : device.properties?.rhythm === 'Fast' ? 5 : 10)) * 0.4)
                      : 1,
                    shadowColor: device.status === 'on' ? '#ffb74d' : 'transparent',
                    shadowBlur: device.status === 'on' ? ((device.properties?.brightness ?? 50) / 100) * 20 : 0
                  }"
                />
                <!-- 内圈光晕 -->
                <v-circle
                  v-if="device.status === 'on'"
                  :config="{
                    x: 40,
                    y: 35,
                    radius: 25,
                    fill: '#ffb74d',
                    opacity: (device.properties?.brightness ?? 50) / 100 * (0.2 + Math.sin(windAnimationOffset / (device.properties?.rhythm === 'Slow' ? 15 : device.properties?.rhythm === 'Fast' ? 5 : 10)) * 0.2)
                  }"
                />
              </template>

              <template v-else-if="device.type === 'floor_strip'">
                <!-- 智能感应踢脚灯 - 垂直布局（缩小版） -->
                <!-- 白色背景板 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 15,
                    width: 40,
                    height: 50,
                    fill: '#FFFFFF',
                    stroke: '#E0E0E0',
                    strokeWidth: 1.5,
                    cornerRadius: 4,
                    shadowColor: '#000000',
                    shadowBlur: 4,
                    shadowOpacity: 0.1,
                    shadowOffsetX: 1,
                    shadowOffsetY: 1
                  }"
                />
                
                <!-- 顶部感应器圆形 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 26,
                    radius: 6,
                    fill: device.properties?.motionDetected ? '#4CAF50' : '#757575',
                    stroke: '#424242',
                    strokeWidth: 1.5
                  }"
                />
                <!-- 感应器指示灯 -->
                <v-circle
                  v-if="device.properties?.motionDetected"
                  :config="{
                    x: 40,
                    y: 26,
                    radius: 3,
                    fill: '#FFEB3B',
                    shadowColor: '#FFEB3B',
                    shadowBlur: 6
                  }"
                />
                
                <!-- 底部矩形灯带 -->
                <v-rect
                  :config="{
                    x: 26,
                    y: 40,
                    width: 28,
                    height: 20,
                    fill: device.status === 'on' 
                      ? (device.properties?.color || '#FFD700')
                      : '#424242',
                    cornerRadius: 2,
                    opacity: device.status === 'on' 
                      ? ((device.properties?.brightness || 80) / 100)
                      : 1,
                    shadowColor: device.status === 'on' 
                      ? (device.properties?.color || '#FFD700')
                      : 'transparent',
                    shadowBlur: device.status === 'on' ? 12 : 0
                  }"
                />
                <!-- 灯带边框 -->
                <v-rect
                  :config="{
                    x: 26,
                    y: 40,
                    width: 28,
                    height: 20,
                    stroke: '#616161',
                    strokeWidth: 1,
                    cornerRadius: 2
                  }"
                />
              </template>

              <template v-else-if="device.type === 'window_actuator'">
                <!-- 智能窗户开合器 -->
                <!-- 窗框 -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 15,
                    width: 50,
                    height: 50,
                    fill: '#f5f5f5',
                    stroke: '#666',
                    strokeWidth: 3,
                    cornerRadius: 2
                  }"
                />
                <!-- 窗户（根据开合百分比移动） -->
                <v-rect
                  :config="{
                    x: 20 + (device.properties?.openPercent || 0) * 0.2,
                    y: 20,
                    width: 20,
                    height: 40,
                    fill: '#e3f2fd',
                    stroke: '#666',
                    strokeWidth: 2,
                    opacity: 0.7
                  }"
                />
                <!-- 电机图标 -->
                <v-circle
                  :config="{
                    x: 55,
                    y: 25,
                    radius: 6,
                    fill: device.status === 'on' ? '#4caf50' : '#999',
                    stroke: '#333',
                    strokeWidth: 1
                  }"
                />
              </template>

              <template v-else-if="device.type === 'air_monitor'">
                <!-- 空气质量监测仪 -->
                <!-- 主体 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 20,
                    width: 40,
                    height: 45,
                    fill: '#ffffff',
                    stroke: '#333',
                    strokeWidth: 2,
                    cornerRadius: 8
                  }"
                />
                <!-- 显示屏 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 25,
                    width: 30,
                    height: 20,
                    fill: device.status === 'on' ? '#1e88e5' : '#333',
                    cornerRadius: 3
                  }"
                />
                <!-- PM2.5数值显示 -->
                <v-text
                  v-if="device.status === 'on'"
                  :config="{
                    text: device.properties?.pm25 ? `${device.properties.pm25}` : '25',
                    fontSize: 14,
                    fontStyle: 'bold',
                    x: 25,
                    y: 30,
                    width: 30,
                    align: 'center',
                    fill: '#ffffff'
                  }"
                />
                <!-- 质量指示灯 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 55,
                    radius: 6,
                    fill: device.status === 'on' 
                      ? (device.properties?.pm25 <= 50 ? '#4caf50'
                        : device.properties?.pm25 <= 100 ? '#ff9800'
                        : '#f44336')
                      : '#999'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'towel_heater'">
                <!-- 智能毛巾加热架 -->
                <!-- 加热架主体 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 20,
                    width: 30,
                    height: 45,
                    fill: '#e0e0e0',
                    stroke: '#666',
                    strokeWidth: 2,
                    cornerRadius: 3
                  }"
                />
                <!-- 加热管（3根横杆） -->
                <v-rect
                  :config="{
                    x: 28,
                    y: 28,
                    width: 24,
                    height: 4,
                    fill: device.status === 'on' ? '#ff5722' : '#999',
                    cornerRadius: 2
                  }"
                />
                <v-rect
                  :config="{
                    x: 28,
                    y: 40,
                    width: 24,
                    height: 4,
                    fill: device.status === 'on' ? '#ff5722' : '#999',
                    cornerRadius: 2
                  }"
                />
                <v-rect
                  :config="{
                    x: 28,
                    y: 52,
                    width: 24,
                    height: 4,
                    fill: device.status === 'on' ? '#ff5722' : '#999',
                    cornerRadius: 2
                  }"
                />
                <!-- 温度指示 -->
                <v-circle
                  :config="{
                    x: 50,
                    y: 25,
                    radius: 3,
                    fill: device.status === 'on' ? '#ff5722' : '#999'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'smart_doorbell'">
                <!-- 智能可视门铃 -->
                <!-- 门铃主体 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 20,
                    width: 30,
                    height: 45,
                    fill: '#424242',
                    stroke: '#212121',
                    strokeWidth: 2,
                    cornerRadius: 8
                  }"
                />
                <!-- 摄像头 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 35,
                    radius: 8,
                    fill: device.status === 'on' ? '#1e88e5' : '#666',
                    stroke: '#333',
                    strokeWidth: 1
                  }"
                />
                <!-- 门铃按钮 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 52,
                    radius: 6,
                    fill: device.properties?.pressed ? '#ff5722' : '#f5f5f5',
                    stroke: '#333',
                    strokeWidth: 2
                  }"
                />
                <!-- 指示灯 -->
                <v-circle
                  v-if="device.status === 'on'"
                  :config="{
                    x: 48,
                    y: 28,
                    radius: 2,
                    fill: '#4caf50'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'smart_safe'">
                <!-- 智能保险箱 -->
                <!-- 保险箱主体 -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 20,
                    width: 50,
                    height: 45,
                    fill: '#616161',
                    stroke: '#424242',
                    strokeWidth: 3,
                    cornerRadius: 3
                  }"
                />
                <!-- 门把手/锁 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 42,
                    radius: 10,
                    fill: '#9e9e9e',
                    stroke: '#424242',
                    strokeWidth: 2
                  }"
                />
                <!-- 锁芯 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 42,
                    radius: 4,
                    fill: device.status === 'on' 
                      ? (device.properties?.locked ? '#f44336' : '#4caf50')
                      : '#666'
                  }"
                />
                <!-- 数字键盘指示 -->
                <v-rect
                  :config="{
                    x: 30,
                    y: 25,
                    width: 20,
                    height: 8,
                    fill: device.status === 'on' ? '#4caf50' : '#333',
                    cornerRadius: 2
                  }"
                />
              </template>

              <template v-else-if="device.type === 'vibration_sensor'">
                <!-- 震动传感器 -->
                <!-- 传感器主体 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 30,
                    width: 30,
                    height: 25,
                    fill: '#f5f5f5',
                    stroke: '#333',
                    strokeWidth: 2,
                    cornerRadius: 5
                  }"
                />
                <!-- 感应区域 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 42,
                    radius: 6,
                    fill: device.status === 'on' ? '#ff9800' : '#999'
                  }"
                />
                <!-- 震动波纹效果 -->
                <template v-if="device.status === 'on' && device.properties?.vibrationDetected">
                  <v-circle
                    :config="{
                      x: 40,
                      y: 42,
                      radius: 10 + (windAnimationOffset % 10),
                      stroke: '#ff9800',
                      strokeWidth: 2,
                      opacity: 0.7 - (windAnimationOffset % 10) / 15
                    }"
                  />
                  <v-circle
                    :config="{
                      x: 40,
                      y: 42,
                      radius: 15 + (windAnimationOffset % 10),
                      stroke: '#ff9800',
                      strokeWidth: 2,
                      opacity: 0.4 - (windAnimationOffset % 10) / 25
                    }"
                  />
                </template>
              </template>

              <template v-else-if="device.type === 'laundry_center'">
                <!-- 智能洗烘一体机 - 深灰色系 -->
                <!-- 主体 -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 15,
                    width: 50,
                    height: 50,
                    fill: '#616161',
                    stroke: '#212121',
                    strokeWidth: 2,
                    cornerRadius: 5
                  }"
                />
                <!-- 顶部控制面板背景 -->
                <v-rect
                  :config="{
                    x: 18,
                    y: 18,
                    width: 44,
                    height: 8,
                    fill: '#424242',
                    stroke: '#757575',
                    strokeWidth: 1,
                    cornerRadius: 2
                  }"
                />
                <!-- 左侧横条按钮 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 21,
                    width: 8,
                    height: 2,
                    fill: '#E0E0E0',
                    cornerRadius: 0.5
                  }"
                />
                <!-- 中间竖线分隔 -->
                <v-line
                  :config="{
                    points: [30, 20, 30, 24],
                    stroke: '#757575',
                    strokeWidth: 1.5
                  }"
                />
                <!-- 中间圆形按钮 -->
                <v-circle
                  :config="{
                    x: 37,
                    y: 22,
                    radius: 2.5,
                    fill: device.status === 'on' ? '#4CAF50' : '#9E9E9E',
                    stroke: '#E0E0E0',
                    strokeWidth: 1
                  }"
                />
                <!-- 右侧矩形显示屏 -->
                <v-rect
                  :config="{
                    x: 45,
                    y: 20,
                    width: 14,
                    height: 4,
                    fill: device.status === 'on' ? '#90CAF9' : '#757575',
                    stroke: '#E0E0E0',
                    strokeWidth: 1,
                    cornerRadius: 1
                  }"
                />
                <!-- 舱门 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 43,
                    radius: 16,
                    fill: device.status === 'on' ? '#78909C' : '#424242',
                    stroke: '#212121',
                    strokeWidth: 2.5
                  }"
                />
                <!-- 舱门内圈 -->
                <v-circle
                  :config="{
                    x: 40,
                    y: 43,
                    radius: 12,
                    stroke: '#757575',
                    strokeWidth: 1.5
                  }"
                />
              </template>

              <template v-else-if="device.type === 'smart_oven'">
                <!-- 智能蒸烤箱 - 线条风格（缩小版） -->
                <!-- 烤箱外框 -->
                <v-rect
                  :config="{
                    x: 20,
                    y: 20,
                    width: 40,
                    height: 40,
                    stroke: '#000000',
                    strokeWidth: 2.5,
                    fill: 'transparent',
                    cornerRadius: 6
                  }"
                />
                
                <!-- 顶部控制面板分隔线 -->
                <v-line
                  :config="{
                    points: [20, 32, 60, 32],
                    stroke: '#000000',
                    strokeWidth: 2.5,
                    lineCap: 'round'
                  }"
                />
                
                <!-- 左侧旋钮（圆形） -->
                <v-circle
                  :config="{
                    x: 27,
                    y: 26,
                    radius: 3.5,
                    stroke: '#000000',
                    strokeWidth: 2,
                    fill: 'transparent'
                  }"
                />
                <v-circle
                  :config="{
                    x: 27,
                    y: 26,
                    radius: 1.5,
                    fill: '#000000'
                  }"
                />
                
                <!-- 中间显示屏（椭圆形） -->
                <v-ellipse
                  :config="{
                    x: 40,
                    y: 26,
                    radiusX: 7,
                    radiusY: 3.5,
                    stroke: '#000000',
                    strokeWidth: 2,
                    fill: 'transparent'
                  }"
                />
                
                <!-- 右侧旋钮（圆形） -->
                <v-circle
                  :config="{
                    x: 53,
                    y: 26,
                    radius: 3.5,
                    stroke: '#000000',
                    strokeWidth: 2,
                    fill: 'transparent'
                  }"
                />
                <v-circle
                  :config="{
                    x: 53,
                    y: 26,
                    radius: 1.5,
                    fill: '#000000'
                  }"
                />
                
                <!-- 中间横条把手 -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 37,
                    width: 30,
                    height: 3,
                    fill: 'transparent',
                    stroke: '#000000',
                    strokeWidth: 2,
                    cornerRadius: 1.5
                  }"
                />
                
                <!-- 烤箱门窗口（大矩形） -->
                <v-rect
                  :config="{
                    x: 25,
                    y: 43,
                    width: 30,
                    height: 13,
                    stroke: '#000000',
                    strokeWidth: 2,
                    fill: device.status === 'on' && device.properties?.isHeating 
                      ? '#FFE0B2' 
                      : '#F5F5F5',
                    cornerRadius: 1.5
                  }"
                />
                
                <!-- 加热时的内部光效 -->
                <v-rect
                  v-if="device.status === 'on' && device.properties?.isHeating"
                  :config="{
                    x: 26,
                    y: 44,
                    width: 28,
                    height: 11,
                    fill: '#FF9800',
                    opacity: 0.4,
                    cornerRadius: 1
                  }"
                />
                
                <!-- 底部横条 -->
                <v-line
                  :config="{
                    points: [20, 58, 60, 58],
                    stroke: '#000000',
                    strokeWidth: 2.5,
                    lineCap: 'round'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'smart_bathtub'">
                <!-- 智能浴缸 - 线条风格（按图片重新设计） -->
                <!-- 浴缸顶部边缘（长椭圆） -->
                <v-ellipse
                  :config="{
                    x: 40,
                    y: 30,
                    radiusX: 35,
                    radiusY: 6,
                    stroke: '#333333',
                    strokeWidth: 2.5,
                    fill: 'transparent'
                  }"
                />
                
                <!-- 浴缸左侧弧形轮廓 -->
                <v-path
                  :config="{
                    data: 'M 5 30 Q 3 45 5 55',
                    stroke: '#333333',
                    strokeWidth: 2.5,
                    fill: 'transparent',
                    lineCap: 'round'
                  }"
                />
                
                <!-- 浴缸右侧弧形轮廓 -->
                <v-path
                  :config="{
                    data: 'M 75 30 Q 77 45 75 55',
                    stroke: '#333333',
                    strokeWidth: 2.5,
                    fill: 'transparent',
                    lineCap: 'round'
                  }"
                />
                
                <!-- 浴缸底部边缘（椭圆） -->
                <v-ellipse
                  :config="{
                    x: 40,
                    y: 55,
                    radiusX: 35,
                    radiusY: 4,
                    stroke: '#333333',
                    strokeWidth: 2.5,
                    fill: 'transparent'
                  }"
                />
                
                <!-- 水位显示（根据waterLevel从底部向上填充） -->
                <v-ellipse
                  v-if="device.properties?.waterLevel > 0"
                  :config="{
                    x: 40,
                    y: 55 - (device.properties.waterLevel / 100) * 25,
                    radiusX: 34 - (device.properties.waterLevel / 100) * 3,
                    radiusY: 3 + (device.properties.waterLevel / 100) * 2,
                    fill: device.properties?.waterTemp >= 40 ? '#FFB6C1' : '#87CEEB',
                    opacity: 0.6
                  }"
                />
                <v-rect
                  v-if="device.properties?.waterLevel > 0"
                  :config="{
                    x: 6,
                    y: 55 - (device.properties.waterLevel / 100) * 25,
                    width: 68,
                    height: (device.properties.waterLevel / 100) * 25,
                    fill: device.properties?.waterTemp >= 40 ? '#FFB6C1' : '#87CEEB',
                    opacity: 0.6
                  }"
                />
                
                <!-- 左侧支撑脚 -->
                <v-circle
                  :config="{
                    x: 15,
                    y: 58,
                    radius: 2.5,
                    fill: '#333333',
                    stroke: '#333333',
                    strokeWidth: 1.5
                  }"
                />
                
                <!-- 右侧支撑脚 -->
                <v-circle
                  :config="{
                    x: 65,
                    y: 58,
                    radius: 2.5,
                    fill: '#333333',
                    stroke: '#333333',
                    strokeWidth: 1.5
                  }"
                />
                
                <!-- 水龙头装置 - 弧形管道 -->
                <v-path
                  :config="{
                    data: 'M 10 35 Q 8 25 12 18',
                    stroke: '#666666',
                    strokeWidth: 2,
                    fill: 'transparent',
                    lineCap: 'round'
                  }"
                />
                
                <!-- 水龙头头部（圆形） -->
                <v-circle
                  :config="{
                    x: 12,
                    y: 18,
                    radius: 2.5,
                    fill: '#666666',
                    stroke: '#333333',
                    strokeWidth: 1.5
                  }"
                />
                
                <!-- 水龙头控制旋钮 -->
                <v-circle
                  :config="{
                    x: 18,
                    y: 30,
                    radius: 2,
                    fill: device.status === 'on' 
                      ? (device.properties?.waterTemp >= 40 ? '#FF6B6B' : '#4FC3F7')
                      : '#BDBDBD',
                    stroke: '#333333',
                    strokeWidth: 1.5
                  }"
                />
                
                <!-- 出水效果（水滴） -->
                <template v-if="device.status === 'on' && device.properties?.filling">
                  <v-circle
                    v-for="i in 4"
                    :key="`drop-${i}`"
                    :config="{
                      x: 11 + (i - 2.5) * 0.8,
                      y: 20 + ((windAnimationOffset + i * 5) % 10),
                      radius: 0.8,
                      fill: device.properties?.waterTemp >= 40 ? '#FF6B6B' : '#4FC3F7',
                      opacity: 0.8
                    }"
                  />
                </template>
              </template>

              <template v-else-if="device.type === 'projector_screen'">
                <!-- 智能投影幕布 -->
                <!-- 幕布盒 -->
                <v-rect
                  :config="{
                    x: 15,
                    y: 15,
                    width: 50,
                    height: 8,
                    fill: '#424242',
                    stroke: '#212121',
                    strokeWidth: 2,
                    cornerRadius: 3
                  }"
                />
                <!-- 幕布（根据dropLevel显示展开程度，默认0%收起） -->
                <v-rect
                  :config="{
                    x: 18,
                    y: 23,
                    width: 44,
                    height: ((device.properties?.dropLevel ?? 0) / 100) * 35,
                    fill: '#f5f5f5',
                    stroke: '#666',
                    strokeWidth: 1
                  }"
                />
                <!-- 底部横杆 -->
                <v-rect
                  v-if="(device.properties?.dropLevel ?? 0) > 0"
                  :config="{
                    x: 18,
                    y: 23 + ((device.properties?.dropLevel ?? 0) / 100) * 35,
                    width: 44,
                    height: 3,
                    fill: '#666'
                  }"
                />
                <!-- 状态指示灯 -->
                <v-circle
                  :config="{
                    x: 60,
                    y: 19,
                    radius: 2,
                    fill: device.status === 'on' ? '#4caf50' : '#999'
                  }"
                />
              </template>

              <template v-else-if="device.type === 'ambilight'">
                <!-- 智能屏幕氛围灯带 -->
                <!-- 灯带主体 -->
                <v-rect
                  :config="{
                    x: 10,
                    y: 30,
                    width: 60,
                    height: 20,
                    fill: device.status === 'on' ? (device.properties?.mainColor || '#FF6B6B') : '#666',
                    stroke: '#333',
                    strokeWidth: 2,
                    cornerRadius: 10,
                    shadowColor: device.status === 'on' ? (device.properties?.mainColor || '#FF6B6B') : 'transparent',
                    shadowBlur: device.status === 'on' ? (device.properties?.brightness || 80) / 5 : 0,
                    opacity: device.status === 'on' ? (device.properties?.brightness || 80) / 100 : 1
                  }"
                />
                <!-- LED灯珠效果 -->
                <template v-if="device.status === 'on'">
                  <!-- TV同步模式：彩虹效果 -->
                  <template v-if="device.properties?.syncMode === 'TV'">
                    <v-circle
                      v-for="(color, i) in ['#ff5252', '#ffeb3b', '#4caf50', '#2196f3', '#9c27b0']"
                      :key="`tv-${i}`"
                      :config="{
                        x: 20 + i * 10,
                        y: 40,
                        radius: 4,
                        fill: color,
                        shadowColor: color,
                        shadowBlur: 8
                      }"
                    />
                  </template>
                  <!-- Music同步模式：律动效果 -->
                  <template v-else-if="device.properties?.syncMode === 'Music'">
                    <v-circle
                      v-for="i in 5"
                      :key="`music-${i}`"
                      :config="{
                        x: 20 + (i - 1) * 10,
                        y: 40,
                        radius: 3 + Math.sin(windAnimationOffset / 5 + i) * 2,
                        fill: device.properties?.mainColor || '#FF6B6B',
                        shadowColor: device.properties?.mainColor || '#FF6B6B',
                        shadowBlur: 10
                      }"
                    />
                  </template>
                  <!-- Manual模式：静态 -->
                  <template v-else>
                    <v-circle
                      v-for="i in 5"
                      :key="`manual-${i}`"
                      :config="{
                        x: 20 + (i - 1) * 10,
                        y: 40,
                        radius: 4,
                        fill: device.properties?.mainColor || '#FF6B6B'
                      }"
                    />
                  </template>
                </template>
              </template>

              <template v-else-if="device.type === 'smart_bike'">
                <!-- 智能健身单车 - 缩小版 -->
                <!-- 底座 -->
                <v-ellipse
                  :config="{
                    x: 22,
                    y: 62,
                    radiusX: 8,
                    radiusY: 3,
                    fill: '#2c3e50',
                    opacity: 0.3
                  }"
                />
                <v-ellipse
                  :config="{
                    x: 48,
                    y: 62,
                    radiusX: 8,
                    radiusY: 3,
                    fill: '#2c3e50',
                    opacity: 0.3
                  }"
                />
                <v-rect
                  :config="{
                    x: 17,
                    y: 60,
                    width: 36,
                    height: 3,
                    fill: '#34495e',
                    cornerRadius: 1.5
                  }"
                />
                
                <!-- 后轮 -->
                <v-circle
                  :config="{
                    x: 48,
                    y: 52,
                    radius: 9,
                    fill: '#95a5a6',
                    stroke: '#2c3e50',
                    strokeWidth: 1
                  }"
                />
                <v-circle
                  :config="{
                    x: 48,
                    y: 52,
                    radius: 7,
                    fill: '#34495e'
                  }"
                />
                <v-circle
                  :config="{
                    x: 48,
                    y: 52,
                    radius: 2,
                    fill: '#2c3e50'
                  }"
                />
                
                <!-- 前轮 -->
                <v-circle
                  :config="{
                    x: 22,
                    y: 52,
                    radius: 9,
                    fill: '#95a5a6',
                    stroke: '#2c3e50',
                    strokeWidth: 1
                  }"
                />
                <v-circle
                  :config="{
                    x: 22,
                    y: 52,
                    radius: 7,
                    fill: '#34495e'
                  }"
                />
                <v-circle
                  :config="{
                    x: 22,
                    y: 52,
                    radius: 2,
                    fill: '#2c3e50'
                  }"
                />
                
                <!-- 车架 - 主斜杆 -->
                <v-line
                  :config="{
                    points: [22, 52, 35, 35],
                    stroke: '#2c3e50',
                    strokeWidth: 2.5,
                    lineCap: 'round'
                  }"
                />
                <v-line
                  :config="{
                    points: [35, 35, 48, 52],
                    stroke: '#2c3e50',
                    strokeWidth: 2.5,
                    lineCap: 'round'
                  }"
                />
                <!-- 车架 - 中立杆 -->
                <v-line
                  :config="{
                    points: [35, 35, 35, 47],
                    stroke: '#2c3e50',
                    strokeWidth: 2,
                    lineCap: 'round'
                  }"
                />
                
                <!-- 座椅支架 -->
                <v-line
                  :config="{
                    points: [41, 42, 41, 28],
                    stroke: '#7f8c8d',
                    strokeWidth: 1.5
                  }"
                />
                <!-- 座椅 -->
                <v-ellipse
                  :config="{
                    x: 41,
                    y: 26,
                    radiusX: 5,
                    radiusY: 2,
                    fill: '#2c3e50'
                  }"
                />
                
                <!-- 把手支架 -->
                <v-line
                  :config="{
                    points: [29, 40, 29, 28],
                    stroke: '#7f8c8d',
                    strokeWidth: 1.5
                  }"
                />
                <!-- 把手 -->
                <v-path
                  :config="{
                    data: 'M 25 28 Q 29 26 33 28',
                    stroke: '#2c3e50',
                    strokeWidth: 2,
                    lineCap: 'round',
                    fill: ''
                  }"
                />
                
                <!-- 踏板曲柄（运动时旋转） -->
                <v-line
                  v-if="device.status === 'on' && device.properties?.rpm > 0"
                  :config="{
                    points: [
                      35,
                      47,
                      35 + Math.cos(windAnimationOffset / 3) * 5,
                      47 + Math.sin(windAnimationOffset / 3) * 5
                    ],
                    stroke: '#e74c3c',
                    strokeWidth: 1.5,
                    lineCap: 'round'
                  }"
                />
                <v-line
                  v-if="device.status === 'on' && device.properties?.rpm > 0"
                  :config="{
                    points: [
                      35,
                      47,
                      35 - Math.cos(windAnimationOffset / 3) * 5,
                      47 - Math.sin(windAnimationOffset / 3) * 5
                    ],
                    stroke: '#e74c3c',
                    strokeWidth: 1.5,
                    lineCap: 'round'
                  }"
                />
                <!-- 踏板 -->
                <v-rect
                  v-if="device.status === 'on' && device.properties?.rpm > 0"
                  :config="{
                    x: 35 + Math.cos(windAnimationOffset / 3) * 5 - 1.5,
                    y: 47 + Math.sin(windAnimationOffset / 3) * 5 - 1,
                    width: 4,
                    height: 2,
                    fill: '#34495e',
                    cornerRadius: 0.5
                  }"
                />
                <v-rect
                  v-if="device.status === 'on' && device.properties?.rpm > 0"
                  :config="{
                    x: 35 - Math.cos(windAnimationOffset / 3) * 5 - 1.5,
                    y: 47 - Math.sin(windAnimationOffset / 3) * 5 - 1,
                    width: 4,
                    height: 2,
                    fill: '#34495e',
                    cornerRadius: 0.5
                  }"
                />
                
                <!-- 飞轮 -->
                <v-circle
                  :config="{
                    x: 35,
                    y: 47,
                    radius: 4.5,
                    fill: '#7f8c8d',
                    stroke: '#2c3e50',
                    strokeWidth: 0.8
                  }"
                />
                <v-circle
                  :config="{
                    x: 35,
                    y: 47,
                    radius: 3,
                    fill: '#95a5a6'
                  }"
                />
                
                <!-- 状态指示灯 -->
                <v-circle
                  :config="{
                    x: 35,
                    y: 35,
                    radius: 1.5,
                    fill: device.status === 'on' ? '#2ecc71' : '#95a5a6'
                  }"
                />
              </template>

              <template v-else>
                <!-- 默认设备样式 -->
                <v-rect
                  :config="{
                    width: 80,
                    height: 80,
                    fill: device.id === selectedDeviceId ? '#e6f7ff' : '#ffffff',
                    stroke: device.id === selectedDeviceId ? '#1890ff' : '#d9d9d9',
                    strokeWidth: 2,
                    cornerRadius: 8,
                    shadowColor: 'black',
                    shadowBlur: 5,
                    shadowOpacity: 0.1
                  }"
                />
                <!-- 设备图标 -->
                <v-text
                  :config="{
                    text: getDeviceIcon(device.type),
                    fontSize: 32,
                    x: 24,
                    y: 15,
                    width: 32,
                    align: 'center'
                  }"
                />
              </template>

              <!-- 设备名称（所有设备共用） -->
              <v-text
                :config="{
                  text: device.name,
                  fontSize: 11,
                  x: 0,
                  y: 70,
                  width: 80,
                  align: 'center',
                  fill: '#333',
                  fontStyle: 'bold'
                }"
              />
              
              <!-- 状态指示器（所有设备共用） -->
              <v-circle
                :config="{
                  x: 70,
                  y: 10,
                  radius: 5,
                  fill: device.status === 'on' ? '#52c41a' : '#d9d9d9',
                  stroke: '#fff',
                  strokeWidth: 2
                }"
              />
            </v-group>
          </v-layer>
        </v-stage>
      </div>
    </div>

    <!-- 设备控制面板 -->
    <el-drawer
      v-model="showControlPanel"
      :title="selectedDevice?.name || '设备控制'"
      direction="rtl"
      size="400px"
    >
      <device-control-panel
        v-if="selectedDevice"
        :device="selectedDevice"
        @update="onDeviceUpdate"
        @delete="onDeviceDelete"
      />
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useDeviceStore } from '@/stores/device'
import { useMqttStore } from '@/stores/mqtt'
import { useAuthStore } from '@/stores/auth'
import { deviceApi } from '@/api/device'
import { ElMessage, ElMessageBox } from 'element-plus'
import DeviceControlPanel from '@/components/DeviceControlPanel.vue'
import type { Device } from '@/types/device'

const deviceStore = useDeviceStore()
const mqttStore = useMqttStore()
const authStore = useAuthStore()
const activeCategories = ref(['lighting', 'environment'])
const canvasContainer = ref<HTMLElement>()
const stage = ref()
const selectedDeviceId = ref<string | null>(null)
const showControlPanel = ref(false)
const windAnimationOffset = ref(0)
const isDragging = ref(false)
let dragEndTimeout: number | null = null

// 画布配置
const stageConfig = ref({
  width: 1200,
  height: 800,
  draggable: true
})

// 画布上的设备
const canvasDevices = computed(() => deviceStore.devices)

// 选中的设备
const selectedDevice = computed(() => 
  canvasDevices.value.find(d => d.id === selectedDeviceId.value)
)

// 网格线
const gridLines = computed(() => {
  const lines = []
  const gridSize = 50
  
  // 扩大网格范围，使其覆盖更大的区域（支持拖动和缩放）
  const gridWidth = stageConfig.value.width * 3
  const gridHeight = stageConfig.value.height * 3
  const offsetX = -stageConfig.value.width
  const offsetY = -stageConfig.value.height
  
  // 垂直线
  for (let i = offsetX; i <= gridWidth + offsetX; i += gridSize) {
    lines.push({
      points: [i, offsetY, i, gridHeight + offsetY],
      stroke: '#f0f0f0',
      strokeWidth: 1
    })
  }
  
  // 水平线
  for (let i = offsetY; i <= gridHeight + offsetY; i += gridSize) {
    lines.push({
      points: [offsetX, i, gridWidth + offsetX, i],
      stroke: '#f0f0f0',
      strokeWidth: 1
    })
  }
  
  return lines
})

// 设备图标映射
const deviceIcons: Record<string, string> = {
  ceiling_light: '💡',
  light_strip: '🌈',
  desk_lamp: '🔦',
  curtain: '🪟',
  window_tint: '🪟',
  sleep_aid_lamp: '🌙',
  floor_strip: '💡',
  air_conditioner: '❄️',
  air_purifier: '🌬️',
  humidifier: '💧',
  heater: '🔥',
  window_actuator: '🪟',
  air_monitor: '📊',
  towel_heater: '🧖',
  smart_lock: '🔐',
  camera: '📹',
  smoke_detector: '🚨',
  motion_sensor: '👁️',
  smart_doorbell: '🔔',
  smart_safe: '🔒',
  vibration_sensor: '📳',
  refrigerator: '🧊',
  water_heater: '🚿',
  washing_machine: '🧺',
  laundry_center: '🧺',
  smart_oven: '🍳',
  smart_bathtub: '🛁',
  coffee_maker: '☕',
  smart_toilet: '🚽',
  smart_mirror: '🪞',
  tv: '📺',
  speaker: '🔊',
  projector_screen: '📽️',
  ambilight: '🌈',
  smart_bike: '🚴'
}

// 设备名称映射
const deviceNames: Record<string, string> = {
  ceiling_light: '智能顶灯',
  light_strip: '智能灯带',
  desk_lamp: '智能台灯',
  curtain: '智能窗帘',
  window_tint: '智能变色玻璃',
  sleep_aid_lamp: '智能床头呼吸灯',
  floor_strip: '智能感应踢脚灯',
  air_conditioner: '智能空调',
  air_purifier: '空气净化器',
  humidifier: '加湿器',
  heater: '电暖器',
  window_actuator: '智能窗户开合器',
  air_monitor: '空气质量监测仪',
  towel_heater: '智能毛巾加热架',
  smart_lock: '智能门锁',
  camera: '智能摄像头',
  smoke_detector: '烟雾探测器',
  motion_sensor: '人体感应器',
  smart_doorbell: '智能可视门铃',
  smart_safe: '智能保险箱',
  vibration_sensor: '震动传感器',
  refrigerator: '智能冰箱',
  water_heater: '热水器',
  washing_machine: '洗衣机',
  laundry_center: '智能洗烘一体机',
  smart_oven: '智能烤箱',
  smart_bathtub: '智能浴缸',
  coffee_maker: '智能咖啡机',
  smart_toilet: '智能马桶',
  smart_mirror: '智能魔镜',
  tv: '智能电视',
  speaker: '智能音箱',
  projector_screen: '智能投影幕布',
  ambilight: '智能屏幕氛围灯带',
  smart_bike: '智能健身单车'
}

onMounted(async () => {
  // 先从localStorage加载用户登录状态
  authStore.loadFromStorage()
  
  // 先从localStorage加载设备（快速显示）
  deviceStore.loadFromStorage()
  
  updateCanvasSize()
  window.addEventListener('resize', updateCanvasSize)
  startWindAnimation()
  
  // 添加全局拖拽监听器
  document.addEventListener('dragstart', handleGlobalDragStart)
  document.addEventListener('dragend', handleGlobalDragEnd)
  
  // 从后端加载设备列表（如果用户已登录）
  if (authStore.isLoggedIn) {
    await loadDevicesFromBackend()
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', updateCanvasSize)
  document.removeEventListener('dragstart', handleGlobalDragStart)
  document.removeEventListener('dragend', handleGlobalDragEnd)
})

// 监听MQTT连接状态，连接成功后发布所有设备状态
watch(() => mqttStore.isConnected, (isConnected) => {
  if (isConnected) {
    console.log('🔗 MQTT已连接，发布所有设备状态到控制平台')
    publishAllDevicesToControl()
  }
})

const publishAllDevicesToControl = () => {
  const devices = deviceStore.devices
  console.log(`📤 准备发布 ${devices.length} 个设备的状态`)
  
  devices.forEach((device: Device) => {
    const statusTopic = `smart/home/status/${device.id}`
    const statusPayload = JSON.stringify({
      deviceId: device.id,
      name: device.name,
      type: device.type,
      status: device.status,
      isRunning: device.isRunning,
      properties: device.properties,
      position: device.position
    })
    mqttStore.publish(statusTopic, statusPayload)
  })
  
  console.log('✅ 已发布所有设备状态')
}

const handleGlobalDragStart = () => {
  isDragging.value = true
  console.log('Global drag start detected')
  
  // 清除之前的超时
  if (dragEndTimeout !== null) {
    clearTimeout(dragEndTimeout)
  }
}

const loadDevicesFromBackend = async () => {
  try {
    console.log('📥 从后端加载设备列表...')
    
    if (!authStore.userId) {
      console.warn('⚠️ 用户未登录')
      return
    }
    
    const response = await deviceApi.getDevicesByUserId(authStore.userId)
    if (import.meta.env.DEV) {
      console.log('📥 后端返回的设备列表:', response.data)
    }
    
    // 从响应中提取设备数据
    const devices = response.data || []
    
    // 为没有位置的设备设置默认位置
    const devicesWithPosition = devices.map((device: Device) => {
      if (!device.position) {
        device.position = {
          x: 100 + Math.random() * 200,
          y: 100 + Math.random() * 200
        }
      }
      return device
    })
    
    // 使用setDevices替换本地设备列表（会自动保存到localStorage）
    deviceStore.setDevices(devicesWithPosition)
    
    console.log(`✅ 已加载 ${devices.length} 个设备`)
    
    // 如果MQTT已连接，立即发布设备状态
    if (mqttStore.isConnected) {
      publishAllDevicesToControl()
    }
  } catch (error) {
    console.error('❌ 加载设备列表失败:', error)
    ElMessage.error('加载设备列表失败')
  }
}

const handleGlobalDragEnd = () => {
  console.log('Global drag end detected (waiting for drop)')
  
  // 如果 500ms 后还没有 drop 事件，则重置
  dragEndTimeout = window.setTimeout(() => {
    isDragging.value = false
    console.log('Drag timeout - no drop detected')
  }, 500)
}

const startWindAnimation = () => {
  const animate = () => {
    windAnimationOffset.value = (windAnimationOffset.value + 0.5) % 100
    requestAnimationFrame(animate)
  }
  animate()
}

const updateCanvasSize = () => {
  if (canvasContainer.value) {
    stageConfig.value.width = canvasContainer.value.clientWidth
    stageConfig.value.height = canvasContainer.value.clientHeight
  }
}

const getDeviceIcon = (type: string) => {
  return deviceIcons[type] || '📦'
}

// 拖拽开始
const onDragStart = (event: DragEvent, deviceType: string) => {
  console.log('Drag start for device:', deviceType)
  isDragging.value = true
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = 'copy'
    event.dataTransfer.setData('text/plain', deviceType)
    event.dataTransfer.setData('deviceType', deviceType)
    console.log('Data transfer set successfully')
  }
}

// 拖拽进入画布
const onDragEnter = (event: DragEvent) => {
  console.log('Drag enter detected')
  isDragging.value = true
  if (event.dataTransfer) {
    event.dataTransfer.dropEffect = 'copy'
  }
}

// 拖拽悬停
const onDragOver = (event: DragEvent) => {
  console.log('Drag over detected')
  event.preventDefault()
  if (event.dataTransfer) {
    event.dataTransfer.dropEffect = 'copy'
  }
}

// 放置设备
const onDrop = async (event: DragEvent) => {
  console.log('Drop event triggered')
  event.preventDefault()
  event.stopPropagation()
  
  // 清除拖拽结束超时
  if (dragEndTimeout !== null) {
    clearTimeout(dragEndTimeout)
    dragEndTimeout = null
  }
  
  isDragging.value = false
  
  let deviceType = event.dataTransfer?.getData('deviceType')
  console.log('Device type from deviceType:', deviceType)
  if (!deviceType) {
    deviceType = event.dataTransfer?.getData('text/plain')
    console.log('Device type from text/plain:', deviceType)
  }
  if (!deviceType) {
    console.log('No device type found')
    return
  }

  console.log('Dropping device:', deviceType, 'at position:', event.clientX, event.clientY)

  const rect = canvasContainer.value?.getBoundingClientRect()
  if (!rect) {
    console.log('Canvas container not found')
    return
  }
  
  const x = event.clientX - rect.left
  const y = event.clientY - rect.top

  console.log('Calculated position:', { x, y })

  const defaultName = deviceNames[deviceType] || '未知设备'
  let deviceName = ''
  
  try {
    const result = await ElMessageBox.prompt(
      `请输入${defaultName}的名称`,
      '添加设备',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputValue: defaultName,
        inputPattern: /.+/,
        inputErrorMessage: '设备名称不能为空'
      }
    )
    // ElMessageBox.prompt 返回的是 { value: string }
    deviceName = (result as any).value || defaultName
  } catch (error) {
    console.log('用户取消了设备添加')
    return
  }

  // 生成设备ID
  const deviceId = `${deviceType}_${Date.now()}`
  
  // 创建设备
  const newDevice: Device = {
    id: deviceId,
    userId: authStore.userId || 0,
    name: deviceName,
    type: deviceType as any,
    status: 'off',
    position: { x, y },
    properties: {},
    isRunning: false,
    createdAt: new Date().toISOString()
  }

  // 添加到本地store
  deviceStore.addDevice(newDevice)
  
  // 通过 MQTT 通知后端创建设备
  const createTopic = 'smart/home/device/create'
  const createPayload = JSON.stringify({
    cmd: 'create',
    deviceId: deviceId,
    deviceType: deviceType,
    deviceName: deviceName,
    position: { x, y }
  })
  console.log('📤 Creating device via MQTT:', createPayload)
  mqttStore.publish(createTopic, createPayload)
  
  // 发布设备状态到MQTT，让控制平台同步
  const statusTopic = `smart/home/status/${deviceId}`
  const statusPayload = JSON.stringify({
    deviceId: deviceId,
    name: deviceName,
    type: deviceType,
    status: newDevice.status,
    isRunning: newDevice.isRunning,
    properties: newDevice.properties,
    position: { x, y }
  })
  console.log('📤 Publishing device status:', statusPayload)
  mqttStore.publish(statusTopic, statusPayload)
  
  ElMessage.success(`${deviceName} 已添加到画布`)
}

// 设备拖拽结束
const onDeviceDragEnd = (device: Device, event: any) => {
  const node = event.target
  const newPosition = { x: node.x(), y: node.y() }
  device.position.x = newPosition.x
  device.position.y = newPosition.y
  deviceStore.updateDevice(device.id, { position: newPosition })
  console.log('Device dragged to:', newPosition)
}

// 选择设备
const selectDevice = (device: Device) => {
  console.log('Selecting device:', device.id, device.name)
  selectedDeviceId.value = device.id
  showControlPanel.value = true
  console.log('Control panel should be visible:', showControlPanel.value)
}

// 点击画布空白处
const handleStageClick = (event: any) => {
  if (event.target === event.target.getStage()) {
    selectedDeviceId.value = null
  }
}

// 设备更新
const onDeviceUpdate = (updates: Partial<Device>) => {
  if (selectedDevice.value) {
    deviceStore.updateDevice(selectedDevice.value.id, updates)
  }
}

// 删除设备
const onDeviceDelete = async () => {
  if (!selectedDevice.value) return
  
  try {
    // 先调用后端API删除设备
    await deviceApi.deleteDevice(selectedDevice.value.id)
    
    // 通过MQTT发送删除命令
    const topic = `smart/home/control/${selectedDevice.value.id}`
    const payload = JSON.stringify({ cmd: 'delete', params: {} })
    mqttStore.publish(topic, payload)
    
    // 从本地store移除设备
    deviceStore.removeDevice(selectedDevice.value.id)
    showControlPanel.value = false
    selectedDeviceId.value = null
    ElMessage.success('设备已删除')
  } catch (error) {
    console.error('删除设备失败:', error)
    ElMessage.error('删除设备失败')
  }
}

// 清空画布
const clearAll = async () => {
  if (canvasDevices.value.length === 0) {
    ElMessage.info('画布已经是空的')
    return
  }
  
  ElMessageBox.confirm('确定要清空画布上的所有设备吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 先收集所有设备ID
      const deviceIds = canvasDevices.value.map(device => device.id)
      
      // 调用后端API删除所有设备
      await Promise.all(deviceIds.map(id => deviceApi.deleteDevice(id)))
      
      // 通过MQTT发送删除命令
      deviceIds.forEach(id => {
        const topic = `smart/home/control/${id}`
        const payload = JSON.stringify({ cmd: 'delete', params: {} })
        mqttStore.publish(topic, payload)
      })
      
      // 从本地store移除所有设备
      deviceIds.forEach(id => {
        deviceStore.removeDevice(id)
      })
      
      ElMessage.success('画布已清空')
    } catch (error) {
      console.error('清空画布失败:', error)
      ElMessage.error('清空画布失败')
    }
  })
}

// 缩放控制
const zoomIn = () => {
  const stageNode = stage.value?.getNode()
  if (stageNode) {
    const oldScale = stageNode.scaleX()
    const newScale = oldScale * 1.2
    stageNode.scale({ x: newScale, y: newScale })
  }
}

const zoomOut = () => {
  const stageNode = stage.value?.getNode()
  if (stageNode) {
    const oldScale = stageNode.scaleX()
    const newScale = oldScale / 1.2
    stageNode.scale({ x: newScale, y: newScale })
  }
}

const resetZoom = () => {
  const stageNode = stage.value?.getNode()
  if (stageNode) {
    stageNode.scale({ x: 1, y: 1 })
    stageNode.position({ x: 0, y: 0 })
  }
}
</script>

<style scoped>
.simulator-container {
  display: flex;
  height: 100%;
  background: #f5f5f5;
}

.device-library {
  width: 280px;
  background: white;
  border-right: 1px solid #e8e8e8;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.library-header {
  padding: 20px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.library-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.device-categories {
  flex: 1;
  overflow-y: auto;
  border: none;
}

.device-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  cursor: move;
  transition: all 0.2s;
  user-select: none;
}

.device-item:hover {
  background: #f0f0f0;
}

.device-icon {
  font-size: 24px;
  margin-right: 12px;
}

.canvas-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
}

.canvas-toolbar {
  padding: 15px 20px 15px 20px;
  background: white;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 10;
}

.canvas-toolbar .el-button-group {
  margin-right: 40px;
}

.device-count {
  font-size: 14px;
  color: #666;
}

.canvas-container {
  flex: 1;
  background: #fafafa;
  position: relative;
  overflow: hidden;
  min-height: 500px;
}

.drop-zone {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 10;
  pointer-events: none;
}

.drop-zone.active {
  pointer-events: auto;
}
</style>
