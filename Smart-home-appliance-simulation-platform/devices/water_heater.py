import time
from devices.base import BaseDevice


class WaterHeater(BaseDevice):
    """热水器设备"""
    
    def __init__(self, device_id):
        super().__init__(device_id, "water_heater")
        self.current_temp = 25
        self.target_temp = 50
        self.mode = "storage"
        self.available_people = 3
        self.reserve_time = None
        self.heating = False

    def set_target_temp(self, temp):
        """设置目标温度"""
        if self.status != "on":
            return {"code": 500, "msg": "热水器未开启"}
        if 30 <= temp <= 75:
            self.target_temp = temp
            self.heating = True
            return {"code": 200, "msg": f"目标温度已设置为{temp}℃", "targetTemp": self.target_temp}
        return {"code": 400, "msg": "温度超出范围（30-75）"}

    def set_mode(self, mode):
        """设置工作模式"""
        if self.status != "on":
            return {"code": 500, "msg": "热水器未开启"}
        valid_modes = ["instant", "storage", "eco"]
        if mode in valid_modes:
            self.mode = mode
            return {"code": 200, "msg": f"工作模式已切换为{mode}", "mode": self.mode}
        return {"code": 400, "msg": "不支持的工作模式"}

    def set_reserve(self, time_str):
        """设置预约时间"""
        if self.status != "on":
            return {"code": 500, "msg": "热水器未开启"}
        self.reserve_time = time_str
        return {"code": 200, "msg": "预约时间已设置", "reserveTime": self.reserve_time}

    def handle_command(self, cmd, params):
        """处理指令"""
        if cmd == "on":
            if self.status != "on":
                self.toggle()
            return {"code": 200, "msg": f"热水器已{self.status}", "status": self.status}
        elif cmd == "off":
            if self.status != "off":
                self.toggle()
            return {"code": 200, "msg": f"热水器已{self.status}", "status": self.status}
        elif cmd == "toggle":
            self.toggle()
            return {"code": 200, "msg": f"热水器已{self.status}", "status": self.status}
        elif cmd == "set_target_temp":
            temp = int(params.get("temp", 50))
            return self.set_target_temp(temp)
        elif cmd == "set_mode":
            mode = params.get("mode", "storage")
            return self.set_mode(mode)
        elif cmd == "set_reserve":
            time_str = params.get("time")
            return self.set_reserve(time_str)
        else:
            return {"code": 400, "msg": "未知指令"}

    def get_status(self):
        """获取状态"""
        if self.heating and self.current_temp < self.target_temp:
            self.current_temp += 1
            if self.current_temp >= self.target_temp:
                self.heating = False
        
        if self.status == "on":
            if self.mode == "storage":
                self.available_people = min(5, max(1, int((self.current_temp - 25) / 10)))
            elif self.mode == "instant":
                self.available_people = 2
            elif self.mode == "eco":
                self.available_people = min(4, max(1, int((self.current_temp - 25) / 12)))
        
        return {
            "device_id": self.device_id,
            "type": self.device_type,
            "status": self.status,
            "currentTemp": self.current_temp,
            "targetTemp": self.target_temp,
            "mode": self.mode,
            "availablePeople": self.available_people,
            "reserveTime": self.reserve_time,
            "heating": self.heating,
            "timestamp": time.time()
        }
