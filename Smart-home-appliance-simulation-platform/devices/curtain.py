import time
from devices.base import BaseDevice


class Curtain(BaseDevice):
    """窗帘设备"""
    
    def __init__(self, device_id):
        super().__init__(device_id, "curtain")
        self.open_level = 0
        self.is_running = False

    def set_open_level(self, open_level):
        """设置打开程度"""
        if 0 <= open_level <= 100:
            self.open_level = open_level
            if open_level > 0:
                self.status = "on"
            else:
                self.status = "off"
            return {"code": 200, "msg": f"窗帘已设置为{open_level}%", "openLevel": self.open_level}
        return {"code": 400, "msg": "打开程度超出范围（0-100）"}

    def handle_command(self, cmd, params):
        """处理指令"""
        if cmd == "on":
            self.status = "on"
            self.open_level = 100
            return {"code": 200, "msg": "窗帘已打开", "status": self.status, "openLevel": self.open_level}
        elif cmd == "off":
            self.status = "off"
            self.open_level = 0
            return {"code": 200, "msg": "窗帘已关闭", "status": self.status, "openLevel": self.open_level}
        elif cmd == "toggle":
            if self.status == "on":
                self.status = "off"
                self.open_level = 0
            else:
                self.status = "on"
                self.open_level = 100
            return {"code": 200, "msg": f"窗帘已{self.status}", "status": self.status, "openLevel": self.open_level}
        elif cmd == "set_property":
            open_level = params.get("openLevel", 100)
            return self.set_open_level(open_level)
        elif cmd == "set_open_level":
            open_level = int(params.get("openLevel", 100))
            return self.set_open_level(open_level)
        else:
            return {"code": 400, "msg": "未知指令"}

    def get_status(self):
        """获取状态"""
        return {
            "device_id": self.device_id,
            "type": self.device_type,
            "status": self.status,
            "openLevel": self.open_level,
            "isRunning": self.is_running,
            "timestamp": time.time()
        }
