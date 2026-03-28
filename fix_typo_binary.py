file_path = r'g:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform\src\main\java\com\smarthome\ai\DeepSeekService.java'

with open(file_path, 'rb') as f:
    content = f.read()

try:
    content = content.decode('utf-8')
except:
    content = content.decode('utf-8', errors='ignore')

content = content.replace('air_conditioner', 'air_conditioner')

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(content)

print('Fixed air_conditioner to air_conditioner')