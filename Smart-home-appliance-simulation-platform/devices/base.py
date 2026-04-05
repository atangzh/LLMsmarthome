import time
from abc import ABC, abstractmethod


class BaseDevice(ABC):
    """设备基类"""
    
    def __init__(self, device_id, device_type):
        self.device_id = device_id
        self.device_type = device_type
        self.status = "off"

    @abstractmethod
    def handle_command(self, cmd, params):
        """处理设备指令"""
        pass

    @abstractmethod
    def get_status(self):
        """获取设备状态"""
        pass

    def toggle(self):
        """开关切换"""
        self.status = "on" if self.status == "off" else "off"
        return self.status
