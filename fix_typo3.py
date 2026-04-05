file_path = r'g:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform\src\main\java\com\smarthome\ai\DeepSeekService.java'

with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
    content = f.read()

original_count = content.count('air_conditioner')
content = content.replace('air_conditioner', 'air_conditioner')
new_count = content.count('air_conditioner')

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(content)

print(f'Replaced {original_count} occurrences of air_conditioner with air_conditioner')
print(f'New count of air_conditioner: {new_count}')