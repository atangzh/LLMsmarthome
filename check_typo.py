file_path = r'g:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform\src\main\java\com\smarthome\ai\DeepSeekService.java'

with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
    lines = f.readlines()

print(f'Total lines: {len(lines)}')
count = 0
for i, line in enumerate(lines):
    if 'air_conditioner' in line and 'air_conditioner' not in line:
        print(f'Line {i+1}: {line.strip()[:80]}')
        count += 1

print(f'Total lines with air_conditioner typo: {count}')