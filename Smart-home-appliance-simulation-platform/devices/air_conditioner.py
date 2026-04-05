import time
from devices.base import BaseDevice


class AirConditioner(BaseDevice):
    """空调设备"""
    
    def __init__(self, device_id):
        super().__init__(device_id, "air_conditioner")
        self.temp = 25
        self.mode = "cool"

    def toggle(self):
        """开关切换"""
        self.status = "on" if self.status == "off" else "off"
        if self.status == "off":
            self.temp = 25
        return self.status

    def adjust_temp(self, delta):
        """调节温度"""
        if self.status != "on":
            return {"code": 500, "msg": "空调未开启"}
        new_temp = self.temp + delta
        if 16 <= new_temp <= 30:
            self.temp = new_temp
            return {"code": 200, "msg": "温度调整成功", "temp": self.temp}
        return {"code": 400, "msg": "温度超出范围（16-30℃）"}

    def set_mode(self, mode):
        """设置模式"""
        if mode in ["cool", "heat", "fan"]:
            self.mode = mode
            return {"code": 200, "msg": f"模式已切换为{mode}"}
        return {"code": 400, "msg": "不支持的模式"}

    def handle_command(self, cmd, params):
        """处理指令"""
        if cmd == "on":
            if self.status != "on":
                self.toggle()
            return {"code": 200, "msg": f"空调已{self.status}", "status": self.status}
        elif cmd == "off":
            if self.status != "off":
                self.toggle()
            return {"code": 200, "msg": f"空调已{self.status}", "status": self.status}
        elif cmd == "toggle":
            self.toggle()
            return {"code": 200, "msg": f"空调已{self.status}", "status": self.status}
        elif cmd == "adjust_temp":
            delta = int(params.get("delta", 0))
            return self.adjust_temp(delta)
        elif cmd == "set_mode":
            mode = params.get("mode")
            return self.set_mode(mode)
        else:
            return {"code": 400, "msg": "未知指令"}

    def get_status(self):
        """获取状态"""
        return {
            "device_id": self.device_id,
            "type": self.device_type,
            "status": self.status,
            "temp": self.temp,
            "mode": self.mode,
            "timestamp": time.time()
        }
