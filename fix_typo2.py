file_path = r'g:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform\src\main\java\com\smarthome\ai\DeepSeekService.java'

with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
    lines = f.readlines()

fixed_lines = []
for line in lines:
    if 'air_conditioner' in line and 'air_conditioner' not in line:
        fixed_line = line.replace('air_conditioner', 'air_conditioner')
        fixed_lines.append(fixed_line)
        print(f'Fixed line: {line.strip()[:50]}...')
    else:
        fixed_lines.append(line)

with open(file_path, 'w', encoding='utf-8') as f:
    f.writelines(fixed_lines)

print('All air_conditioner typos fixed to air_conditioner')