import time
from config import DEVICES
from utils.network import auto_detect_emqx_ip, get_local_wifi_ip
from utils.mqtt_client import MQTTClientManager
from devices.air_conditioner import AirConditioner
from devices.light import Light


class DeviceFactory:
    """设备工厂类"""
    
    @staticmethod
    def create_device(device_id, device_type=None):
        """根据设备类型创建设备实例"""
        device_classes = {
            'air_conditioner': AirConditioner,
            'ceiling_light': Light,
            'light_strip': Light,
            'desk_lamp': Light,
            'sleep_aid_lamp': Light,
            'floor_strip': Light,
            'ambilight': Light,
        }
        
        device_class = device_classes.get(device_type, Light)
        device = device_class(device_id)
        print(f"📦 创建设备实例：{device_id}，类型：{device_type}")
        return device


def main():
    print("=" * 50)
    print("📱 智能家电仿真平台")
    print(f"💻 自动识别WiFi IP：{get_local_wifi_ip() or '未获取'}")
    
    broker_ip = auto_detect_emqx_ip()
    print(f"🔌 最终使用MQTT IP：{broker_ip or '无'}")
    print("=" * 50)

    if not broker_ip:
        print("🛑 无可用的EMQ X IP，程序退出")
        return

    # 创建设备实例
    devices = {}
    
    # 从配置文件加载设备
    for device_type, config in DEVICES.items():
        device_id = config["device_id"]
        device = DeviceFactory.create_device(device_type, device_id)
        devices[device_id] = device
        print(f"✅ 已创建设备：{device_id} ({device_type})")
    
    # 创建MQTT客户端
    mqtt_manager = MQTTClientManager(broker_ip, devices)
    
    if not mqtt_manager.connect():
        print("🛑 MQTT连接失败，程序退出")
        return

    print(f"📊 已加载 {len(devices)} 个设备，等待指令...")
    print("=" * 50)

    # 主循环
    reconnect_count = 0
    max_reconnect_attempts = 10
    try:
        while True:
            if not mqtt_manager.is_connected():
                reconnect_count += 1
                if reconnect_count > max_reconnect_attempts:
                    print(f"❌ 连续{reconnect_count}次重连失败，等待30秒后重试...")
                    time.sleep(30)
                    reconnect_count = 0
                else:
                    print(f"⚠️ 检测到连接断开，第{reconnect_count}次尝试重连...")
                    mqtt_manager.reconnect()
                    time.sleep(2)
            else:
                reconnect_count = 0
                time.sleep(1)
    except KeyboardInterrupt:
        print("\n🛑 用户终止程序，正在关闭...")
        mqtt_manager.disconnect()
        print("✅ 程序已正常退出")


if __name__ == "__main__":
    main()
