import socket
import subprocess
import re


def get_local_wifi_ip():
    """获取本地WiFi IP地址"""
    try:
        # 尝试获取默认路由对应的IP
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("8.8.8.8", 80))
        ip = s.getsockname()[0]
        s.close()
        return ip
    except Exception:
        return None


def auto_detect_emqx_ip():
    """自动检测EMQ X MQTT代理IP"""
    # 首先尝试本地
    local_ip = get_local_wifi_ip()
    if local_ip:
        return local_ip
    
    # 尝试本地回环
    return "127.0.0.1"
