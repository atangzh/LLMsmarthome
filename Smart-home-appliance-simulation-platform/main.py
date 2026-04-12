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
        print(f"[Device] Created: {device_id}, Type: {device_type}")
        return device


def main():
    print("=" * 50)
    print("Smart Home Appliance Simulator")
    print(f"WiFi IP: {get_local_wifi_ip() or 'Not detected'}")
    
    broker_ip = auto_detect_emqx_ip()
    print(f"MQTT Broker IP: {broker_ip or 'None'}")
    print("=" * 50)

    if not broker_ip:
        print("No EMQ X IP available, exiting")
        return

    # 创建设备实例
    devices = {}
    
    # 从配置文件加载设备
    for device_type, config in DEVICES.items():
        device_id = config["device_id"]
        device = DeviceFactory.create_device(device_type, device_id)
        devices[device_id] = device
        print(f"[OK] Device loaded: {device_id} ({device_type})")
    
    # 创建MQTT客户端
    mqtt_manager = MQTTClientManager(broker_ip, devices)
    
    if not mqtt_manager.connect():
        print("MQTT connection failed, exiting")
        return

    print(f"[Info] {len(devices)} devices loaded, waiting for commands...")
    print("=" * 50)

    # 主循环
    reconnect_count = 0
    max_reconnect_attempts = 10
    try:
        while True:
            if not mqtt_manager.is_connected():
                reconnect_count += 1
                if reconnect_count > max_reconnect_attempts:
                    print(f"[Error] Reconnect failed {reconnect_count} times, waiting 30s...")
                    time.sleep(30)
                    reconnect_count = 0
                else:
                    print(f"[Warning] Connection lost, reconnect attempt {reconnect_count}...")
                    mqtt_manager.reconnect()
                    time.sleep(2)
            else:
                reconnect_count = 0
                time.sleep(1)
    except KeyboardInterrupt:
        print("\n[Info] User interrupted, shutting down...")
        mqtt_manager.disconnect()
        print("[OK] Program exited normally")


if __name__ == "__main__":
    main()
