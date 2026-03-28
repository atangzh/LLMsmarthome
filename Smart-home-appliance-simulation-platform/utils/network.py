import socket
import paho.mqtt.client as mqtt
import time


def get_local_wifi_ip():
    """获取本机WiFi IP（避开VPN）"""
    try:
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("192.168.8.1", 80))
        wifi_ip = s.getsockname()[0]
        s.close()
        if not wifi_ip.startswith("100."):
            return wifi_ip
        return None
    except:
        return None


def test_emqx_connection(ip, port=1883, timeout=1):
    """测试指定IP是否能连接EMQ X"""
    try:
        client = mqtt.Client(
            callback_api_version=mqtt.CallbackAPIVersion.VERSION2,
            client_id=f"test_client_{int(time.time())}"
        )
        client.connect_timeout = timeout
        client.connect(ip, port)
        client.disconnect()
        return True
    except:
        return False


def auto_detect_emqx_ip():
    """
    自动探测能连接EMQ X的IP，调整优先级：
    1. 本机WiFi IP（192.168.8.x）
    2. 127.0.0.1（本地回环）
    3. 扫描192.168.8.1~255网段
    """
    local_wifi_ip = get_local_wifi_ip()
    if local_wifi_ip and test_emqx_connection(local_wifi_ip):
        print(f"✅ 自动识别：优先使用WiFi局域网IP {local_wifi_ip}")
        return local_wifi_ip

    if test_emqx_connection("127.0.0.1"):
        print(f"⚠️ WiFi IP连接失败，降级使用本地回环IP 127.0.0.1")
        return "127.0.0.1"

    print("🔍 正在扫描192.168.8网段可用的EMQ X IP...")
    for i in range(1, 255):
        ip = f"192.168.8.{i}"
        if test_emqx_connection(ip, timeout=0.3):
            print(f"✅ 自动识别：使用网段IP {ip}")
            return ip

    print("❌ 未找到可用的EMQ X IP，请检查EMQ X是否启动！")
    return None
