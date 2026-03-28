import time
from devices.base import BaseDevice


class Light(BaseDevice):
    """灯光设备"""
    
    def __init__(self, device_id):
        super().__init__(device_id, "light")
        self.brightness = 100
        self.color_temp = "neutral"
        self.color = "white"

    def set_brightness(self, brightness):
        """设置亮度"""
        if self.status != "on":
            return {"code": 500, "msg": "灯光未开启"}
        if 0 <= brightness <= 100:
            self.brightness = brightness
            return {"code": 200, "msg": "亮度调整成功", "brightness": self.brightness}
        return {"code": 400, "msg": "亮度超出范围（0-100）"}

    def set_color_temp(self, color_temp):
        """设置色温"""
        if self.status != "on":
            return {"code": 500, "msg": "灯光未开启"}
        valid_temps = ["cold", "neutral", "warm"]
        if color_temp in valid_temps:
            self.color_temp = color_temp
            return {"code": 200, "msg": f"色温已切换为{color_temp}", "colorTemp": self.color_temp}
        return {"code": 400, "msg": "不支持的色温"}

    def set_color(self, color):
        """设置颜色"""
        if self.status != "on":
            return {"code": 500, "msg": "灯光未开启"}
        valid_colors = ["white", "warm", "cool", "red", "green", "blue"]
        if color in valid_colors:
            self.color = color
            return {"code": 200, "msg": f"颜色已切换为{color}", "color": self.color}
        return {"code": 400, "msg": "不支持的颜色"}

    def handle_command(self, cmd, params):
        """处理指令"""
        if cmd == "on":
            if self.status != "on":
                self.toggle()
            return {"code": 200, "msg": f"灯光已{self.status}", "status": self.status}
        elif cmd == "off":
            if self.status != "off":
                self.toggle()
            return {"code": 200, "msg": f"灯光已{self.status}", "status": self.status}
        elif cmd == "toggle":
            self.toggle()
            return {"code": 200, "msg": f"灯光已{self.status}", "status": self.status}
        elif cmd == "set_brightness":
            brightness = int(params.get("brightness", 100))
            return self.set_brightness(brightness)
        elif cmd == "set_color_temp":
            color_temp = params.get("colorTemp", "neutral")
            return self.set_color_temp(color_temp)
        elif cmd == "set_color":
            color = params.get("color", "white")
            return self.set_color(color)
        elif cmd == "set_scene":
            brightness = params.get("brightness", 100)
            color_temp = params.get("colorTemp", "neutral")
            if self.status == "on":
                self.brightness = brightness
                self.color_temp = color_temp
                return {"code": 200, "msg": "场景设置成功", "brightness": self.brightness, "colorTemp": self.color_temp}
            return {"code": 500, "msg": "灯光未开启"}
        else:
            return {"code": 400, "msg": "未知指令"}

    def get_status(self):
        """获取状态"""
        return {
            "device_id": self.device_id,
            "type": self.device_type,
            "status": self.status,
            "brightness": self.brightness,
            "colorTemp": self.color_temp,
            "color": self.color,
            "timestamp": time.time()
        }
