import paho.mqtt.client as mqtt
import json
import time
from config import MQTT_PORT, MQTT_KEEPALIVE, MQTT_TIMEOUT
from devices.light import Light
from devices.air_conditioner import AirConditioner
from devices.water_heater import WaterHeater
from devices.curtain import Curtain


class DeviceFactory:
    """设备工厂类"""
    
    @staticmethod
    def create_device(device_id, device_type=None):
        """根据设备类型创建设备实例"""
        # 从设备ID推断设备类型
        if device_type is None:
            if 'light' in device_id or 'lamp' in device_id or 'strip' in device_id or 'ambilight' in device_id:
                device_type = 'light'
            elif 'air_conditioner' in device_id or 'ac' in device_id:
                device_type = 'air_conditioner'
            elif 'water_heater' in device_id or 'heater' in device_id:
                device_type = 'water_heater'
            elif 'curtain' in device_id:
                device_type = 'curtain'
            else:
                device_type = 'light'
        
        device_classes = {
            'air_conditioner': AirConditioner,
            'light': Light,
            'water_heater': WaterHeater,
            'curtain': Curtain,
        }
        
        device_class = device_classes.get(device_type, Light)
        device = device_class(device_id)
        print(f"📦 创建设备实例：{device_id}，类型：{device_type}")
        return device


class MQTTClientManager:
    def __init__(self, broker_ip, devices=None):
        self.broker_ip = broker_ip
        self.devices = devices if devices else {}
        self.client = None
        self.reconnect_count = 0

    def on_connect(self, client, userdata, flags, rc, properties):
        if rc == 0:
            print(f"✅ MQTT连接成功（状态码：{rc}）")
            # 订阅所有设备的控制主题
            for device_id in self.devices:
                control_topic = f"smart/home/control/{device_id}"
                client.subscribe(control_topic)
                print(f"📌 已订阅控制主题：{control_topic}")
            # 订阅通配符主题以接收所有设备的控制指令
            wildcard_topic = "smart/home/control/#"
            client.subscribe(wildcard_topic)
            print(f"📌 已订阅通配符主题：{wildcard_topic}")
        else:
            print(f"❌ MQTT连接失败（状态码：{rc}）")

    def on_disconnect(self, client, userdata, rc, properties, packet_from_broker):
        if rc != 0:
            print(f"⚠️ MQTT连接断开（状态码：{rc}），将尝试重连...")

    def on_message(self, client, userdata, msg):
        try:
            # 从主题中提取设备ID
            topic_parts = msg.topic.split('/')
            device_id = topic_parts[-1] if len(topic_parts) > 0 else None
            
            if device_id:
                # 如果设备不存在，动态创建
                if device_id not in self.devices:
                    print(f"📦 动态创建设备：{device_id}")
                    device = DeviceFactory.create_device(device_id)
                    self.devices[device_id] = device
                    
                    # 订阅新设备的控制主题
                    control_topic = f"smart/home/control/{device_id}"
                    client.subscribe(control_topic)
                    print(f"📌 已订阅控制主题：{control_topic}")
                
                device = self.devices[device_id]
                payload = json.loads(msg.payload.decode("utf-8"))
                cmd = payload.get("cmd")
                params = payload.get("params", {})
                print(f"\n📥 收到指令：{device_id} - {cmd}，参数：{params}")

                result = device.handle_command(cmd, params)

                status_topic = f"smart/home/status/{device_id}"
                status_data = device.get_status()
                status_data["result"] = result
                client.publish(status_topic, json.dumps(status_data, ensure_ascii=False))
                print(f"📤 发布状态：{json.dumps(status_data, ensure_ascii=False)}")
            else:
                print(f"⚠️ 收到无效的主题：{msg.topic}")

        except Exception as e:
            print(f"❌ 处理指令失败：{str(e)}")
            error_msg = {
                "code": 500,
                "msg": f"指令处理失败：{str(e)}",
                "timestamp": time.time()
            }
            client.publish(f"smart/home/status/{device_id}", 
                         json.dumps(error_msg, ensure_ascii=False))

    def add_device(self, device_id, device):
        """添加设备"""
        self.devices[device_id] = device
        if self.client and self.client.is_connected():
            control_topic = f"smart/home/control/{device_id}"
            self.client.subscribe(control_topic)
            print(f"📌 已添加设备并订阅主题：{control_topic}")

    def connect(self):
        if not self.broker_ip:
            return False

        self.client = mqtt.Client(
            callback_api_version=mqtt.CallbackAPIVersion.VERSION2,
            client_id=f"simulation_platform_{int(time.time())}",
            protocol=mqtt.MQTTv311,
            userdata=self
        )
        self.client.on_connect = self.on_connect
        self.client.on_disconnect = self.on_disconnect
        self.client.on_message = self.on_message
        self.client.connect_timeout = MQTT_TIMEOUT
        self.client.keepalive = MQTT_KEEPALIVE
        self.client.max_inflight_messages = 20
        self.client.max_queued_messages = 100

        try:
            print(f"🔌 正在连接MQTT Broker：{self.broker_ip}:{MQTT_PORT}")
            self.client.connect(self.broker_ip, MQTT_PORT, keepalive=MQTT_KEEPALIVE)
            self.client.loop_start()
            print("🔄 设备仿真平台已启动，等待指令...")
            return True
        except Exception as e:
            print(f"❌ 连接Broker失败：{str(e)}")
            return False

    def is_connected(self):
        return self.client and self.client.is_connected()

    def reconnect(self):
        if self.client:
            self.reconnect_count += 1
            print(f"⚠️ 连接断开，第{self.reconnect_count}次重连...")
            try:
                self.client.reconnect()
            except Exception as e:
                print(f"❌ 重连失败：{str(e)}")

    def disconnect(self):
        if self.client:
            self.client.loop_stop()
            self.client.disconnect()
