import json
import paho.mqtt.client as mqtt
import threading
import time


class MQTTClientManager:
    """MQTT客户端管理器"""
    
    def __init__(self, broker_ip, devices):
        self.broker_ip = broker_ip
        self.devices = devices
        self.client = mqtt.Client()
        self.client.on_connect = self.on_connect
        self.client.on_message = self.on_message
        self.client.on_disconnect = self.on_disconnect
        self.connected = False
        
    def connect(self):
        """连接到MQTT代理"""
        try:
            self.client.connect(self.broker_ip, 1883, 60)
            self.client.loop_start()
            return True
        except Exception as e:
            print(f"[Error] MQTT connection failed: {e}")
            return False
    
    def is_connected(self):
        """检查是否已连接"""
        return self.connected
    
    def reconnect(self):
        """重新连接"""
        try:
            self.client.reconnect()
            return True
        except Exception as e:
            print(f"[Error] MQTT reconnect failed: {e}")
            return False
    
    def disconnect(self):
        """断开连接"""
        self.client.loop_stop()
        self.client.disconnect()
        
    def on_connect(self, client, userdata, flags, rc):
        """连接回调"""
        if rc == 0:
            self.connected = True
            print("[OK] MQTT connected")
            # 订阅控制主题
            for device_id in self.devices:
                topic = f"smart/home/control/{device_id}"
                client.subscribe(topic)
                print(f"[Subscribed] Topic: {topic}")
        else:
            self.connected = False
            print(f"[Error] MQTT connection failed, code: {rc}")
    
    def on_disconnect(self, client, userdata, rc):
        """断开连接回调"""
        self.connected = False
        print(f"[Warning] MQTT disconnected, code: {rc}")
    
    def on_message(self, client, userdata, msg):
        """消息接收回调"""
        try:
            topic = msg.topic
            payload = json.loads(msg.payload.decode('utf-8'))
            print(f"[Received] Topic: {topic}, Payload: {payload}")
            
            # 解析设备ID
            parts = topic.split('/')
            if len(parts) >= 4 and parts[3]:
                device_id = parts[3]
                if device_id in self.devices:
                    device = self.devices[device_id]
                    cmd = payload.get('cmd')
                    params = payload.get('params', {})
                    
                    # 执行命令
                    if hasattr(device, cmd):
                        method = getattr(device, cmd)
                        if params:
                            method(**params)
                        else:
                            method()
                        print(f"[OK] Executed command: {cmd} on device {device_id}")
                        
                        # 发布状态更新
                        self.publish_status(device_id, device.get_status())
                    else:
                        print(f"[Warning] Device {device_id} does not support command: {cmd}")
        except Exception as e:
            print(f"[Error] Failed to process message: {e}")
    
    def publish_status(self, device_id, status):
        """发布设备状态"""
        topic = f"smart/home/status/{device_id}"
        payload = json.dumps(status)
        self.client.publish(topic, payload)
        print(f"[Published] Status to topic: {topic}")
