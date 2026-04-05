file_path = r'g:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform\src\main\java\com\smarthome\ai\DeepSeekService.java'

with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
    content = f.read()

replacements = {
    '风�?': '风速',
    '加湿�?': '加湿器',
    '电暖�?': '电暖器',
    'PM2.5�?': 'PM2.5值',
    'CO2�?': 'CO2值',
    '毛巾加热�?': '毛巾加热架',
    '开�?': '开关',
    '状�?': '状态',
    '摄像�?': '摄像头',
    '烟雾探测�?': '烟雾探测器',
    '人体感应�?': '人体感应器',
    '水浸传感�?': '水浸传感器',
    '门磁传感�?': '门磁传感器',
    '保险�?': '保险箱',
    '震动传感�?': '震动传感器',
    '热水�?': '热水器',
    '灵敏�?': '灵敏度',
    '分辨�?': '分辨率',
    '透明�?': '透明度',
    '助眠�?': '助眠灯',
    '氛围�?': '氛围灯',
}

original_count = 0
for old_text, new_text in replacements.items():
    count = content.count(old_text)
    if count > 0:
        print(f'Found {count} occurrences of "{old_text}" -> "{new_text}"')
        content = content.replace(old_text, new_text)
        original_count += count

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(content)

print(f'\nTotal replacements made: {original_count}')
print('Character encoding issues fixed!')