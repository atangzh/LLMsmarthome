#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
SmartHome DeepSeek 适配器 - 零下载版
自动检测本地DeepSeek模型，生成家居控制专用数据，LoRA微调
支持：DeepSeek-V3/R1（MoE架构）| DeepSeek-Coder（若可用）
"""

import os
import sys
import json
import subprocess
import argparse
import shutil
from pathlib import Path
from typing import List, Dict, Optional
import glob

# ==================== 自动发现本地模型 ====================
def find_local_deepseek():
    """自动搜索常见路径下的DeepSeek模型"""
    search_paths = [
        "G:/SimHomeLLM/models/*eepseek*",  # Windows
        "G:/SimHomeLLM/DeepSeek*",
        "/mnt/g/SimHomeLLM/models/*eepseek*",  # WSL
        "./models/*eepseek*",
        "../models/*eepseek*",
        "D:/models/DeepSeek*",
        "E:/AI/Models/DeepSeek*"
    ]

    for pattern in search_paths:
        matches = glob.glob(pattern, recursive=False)
        if matches:
            # 找到包含config.json的目录
            for match in matches:
                config_path = Path(match) / "config.json"
                if config_path.exists():
                    print(f"✅ 自动发现DeepSeek模型: {match}")
                    return Path(match)

    # 手动输入
    print("⚠️ 未自动发现DeepSeek模型")
    manual = input("请输入DeepSeek模型文件夹路径 (如 G:/models/DeepSeek-V3): ").strip()
    return Path(manual)

# 配置 - 使用发现的模型
PROJECT_ROOT = Path("G:/SimHomeLLM") if sys.platform == "win32" else Path.home() / "SimHomeLLM"
BASE_MODEL_PATH = find_local_deepseek()
ADAPTER_PATH = PROJECT_ROOT / "models" / "smarthome-ds-adapter"
MERGED_MODEL_PATH = PROJECT_ROOT / "models" / "SmartHome-DeepSeek"
DATA_PATH = PROJECT_ROOT / "training" / "data"

# DeepSeek特殊配置
DEEPSEEK_CONFIG = {
    "template": "deepseek",  # LLaMA-Factory支持的template
    "special_tokens": {
        "system": "<|system|>",
        "user": "<|user|>",
        "assistant": "<|assistant|>",
        "end": "<|end|>"
    }
}

# ==================== 设备知识库（同前）====================
DEVICE_SCHEMA = {
    "device_types": {
        "air_conditioner": {
            "name": "智能空调",
            "properties": {
                "temp": {"type": "integer", "min": 16, "max": 30, "unit": "℃"},
                "mode": {"type": "enum", "values": ["cool", "heat", "fan", "dry"]},
                "fanSpeed": {"type": "enum", "values": ["low", "medium", "high", "auto"]}
            }
        },
        "ceiling_light": {
            "name": "智能顶灯",
            "properties": {
                "brightness": {"type": "integer", "min": 0, "max": 100},
                "colorTemp": {"type": "enum", "values": ["cold", "neutral", "warm"]}
            }
        },
        "curtain": {
            "name": "智能窗帘",
            "properties": {
                "position": {"type": "integer", "min": 0, "max": 100}
            }
        },
        "smart_lock": {
            "name": "智能门锁",
            "properties": {"locked": {"type": "boolean"}}
        },
        "air_purifier": {
            "name": "空气净化器",
            "properties": {"speed": {"type": "enum", "values": ["sleep", "auto", "strong"]}}
        }
    },
    "rooms": ["客厅", "主卧", "次卧", "书房", "厨房", "卫生间", "阳台"],
    "scenes": {
        "movie_mode": [{"device": "ceiling_light", "brightness": 20}, {"device": "curtain", "position": 0}],
        "sleep_mode": [{"device": "air_conditioner", "temp": 26}, {"device": "ceiling_light", "status": "off"}]
    }
}

# ==================== 数据生成器（DeepSeek优化版）====================
class DeepSeekDataGenerator:
    """针对DeepSeek MoE架构优化的数据生成器"""

    def __init__(self):
        self.schema = DEVICE_SCHEMA

    def generate(self, num_samples: int = 1500):
        """生成训练数据 - DeepSeek格式（支持长思维链但抑制过度思考）"""
        print(f"📝 正在为DeepSeek生成{num_samples}条训练数据...")

        data = []
        data.extend(self._generate_direct_control(num_samples // 3))
        data.extend(self._generate_implicit_intent(num_samples // 3))
        data.extend(self._generate_coreference(num_samples // 3))
        data.extend(self._generate_scene_complex(num_samples // 6))

        # 保存为DeepSeek格式（conversation + 强制JSON输出）
        self._save(DATA_PATH / "ds_smarthome.json", data)

        # 生成dataset_info
        dataset_info = {
            "smarthome_deepseek": {
                "file_name": "ds_smarthome.json",
                "formatting": "sharegpt",
                "columns": {"messages": "conversations"},
                "tags": {
                    "role_tag": "from",
                    "content_tag": "value",
                    "user_tag": "human",
                    "assistant_tag": "gpt",
                    "system_tag": "system"
                }
            }
        }
        self._save(DATA_PATH / "dataset_info.json", dataset_info)
        print(f"✅ 生成完成：{len(data)}条数据")

    def _generate_direct_control(self, n: int) -> List[Dict]:
        """直接控制指令 - 简单明确"""
        import random
        data = []

        templates = [
            ("打开{room}的{device}", "turn_on"),
            ("关闭{room}的{device}", "turn_off"),
            ("把{room}{device}调到{value}度", "set_temp"),
            ("{device}亮度调到{percent}", "set_brightness"),
            ("开启{scene}", "activate_scene")
        ]

        for _ in range(n):
            template, action = random.choice(templates)
            room = random.choice(self.schema["rooms"])
            device_info = random.choice(list(self.schema["device_types"].items()))
            device_type, info = device_info

            text = template.format(
                room=room,
                device=info["name"].replace("智能", ""),
                value=random.randint(16, 30),
                percent=random.randint(0, 100),
                scene=random.choice(list(self.schema["scenes"].keys()))
            )

            # DeepSeek输出格式：简短推理 + 强制JSON
            output = self._create_ds_output(text, action, device_type, room)

            conversation = [
                {"from": "system", "value": "你是智能家居中枢。规则：1.先简短分析 2.必须输出JSON 3.不要多余解释"},
                {"from": "human", "value": text},
                {"from": "gpt", "value": output}
            ]
            data.append({"conversations": conversation})

        return data

    def _generate_implicit_intent(self, n: int) -> List[Dict]:
        """模糊意图理解 - DeepSeek强项"""
        import random
        data = []

        fuzzy_cases = [
            ("有点冷", "air_conditioner", "temp", +2, "用户感到寒冷，需提高室温"),
            ("太亮了", "ceiling_light", "brightness", -30, "环境过亮，需降低照明"),
            ("想看电影", "scene", "movie_mode", None, "用户想观影，需暗光+关闭窗帘"),
            ("准备睡觉", "scene", "sleep_mode", None, "睡眠场景，调温+关灯"),
            ("空气不好", "air_purifier", "speed", "strong", "空气质量差，加强净化")
        ]

        for _ in range(n):
            text, device, prop, value, reasoning = random.choice(fuzzy_cases)
            room = random.choice(self.schema["rooms"])

            # DeepSeek思维链格式（简短）
            if device == "scene":
                json_output = json.dumps({
                    "intent": "scene",
                    "scene": prop,
                    "actions": self.schema["scenes"][prop],
                    "reasoning": reasoning
                }, ensure_ascii=False)
            else:
                json_output = json.dumps({
                    "intent": "adjust",
                    "device": f"{room}_{device}",
                    "property": prop,
                    "value": value,
                    "reasoning": reasoning
                }, ensure_ascii=False)

            # DeepSeek-R1特别格式：推理过程用<thinking>包裹（训练时可选）
            output = f"<thinking>{reasoning}</thinking>\n{json_output}"

            conversation = [
                {"from": "system", "value": "分析用户需求并输出JSON。格式：<thinking>推理</thinking>\n{JSON}"},
                {"from": "human", "value": text},
                {"from": "gpt", "value": output}
            ]
            data.append({"conversations": conversation})

        return data

    def _generate_coreference(self, n: int) -> List[Dict]:
        """指代消解 - 上下文理解"""
        import random
        data = []

        for _ in range(n):
            room = random.choice(self.schema["rooms"])
            device = random.choice(["灯", "空调", "窗帘"])

            # 多轮对话
            conversation = [
                {"from": "system", "value": "理解上下文中的'那个'、'它'指代"},
                {"from": "human", "value": f"打开{room}的{device}"},
                {"from": "gpt", "value": f"<thinking>用户开启{room}{device}</thinking>\n" +
                 json.dumps({"action": "on", "device": f"{room}_{device}_1"}, ensure_ascii=False)},
                {"from": "human", "value": random.choice(["太亮了", "关掉它", "调暗一点"])},
                {"from": "gpt", "value": f"<thinking>'它'指代上一轮提到的{room}{device}</thinking>\n" +
                 json.dumps({
                     "action": "adjust",
                     "device": f"{room}_{device}_1",
                     "referent": "上一轮设备",
                     "parameters": {"brightness": -30} if "亮" in "太亮了" else {"status": "off"}
                 }, ensure_ascii=False)}
            ]
            data.append({"conversations": conversation})

        return data

    def _generate_scene_complex(self, n: int) -> List[Dict]:
        """复杂场景组合"""
        import random
        data = []

        for _ in range(n):
            text = "我要出门，开启安防模式"
            output = json.dumps({
                "intent": "composite",
                "actions": [
                    {"device": "smart_lock", "action": "lock"},
                    {"device": "ceiling_light", "action": "off"},
                    {"device": "air_conditioner", "action": "off"},
                    {"device": "camera", "action": "start_recording"}
                ],
                "reasoning": "离家场景：锁门+关闭电器+开启监控"
            }, ensure_ascii=False)

            conversation = [
                {"from": "system", "value": "你是智能家居中枢"},
                {"from": "human", "value": text},
                {"from": "gpt", "value": f"<thinking>离家场景，执行安防序列</thinking>\n{output}"}
            ]
            data.append({"conversations": conversation})

        return data

    def _create_ds_output(self, text: str, action: str, device_type: str, room: str) -> str:
        """创建DeepSeek格式输出"""
        reasoning = f"指令：{action}，目标：{room}{device_type}"
        json_out = json.dumps({
            "action": action,
            "device": f"{room}_{device_type}",
            "raw_text": text
        }, ensure_ascii=False)
        return f"<thinking>{reasoning}</thinking>\n{json_out}"

    def _save(self, path: Path, data: List[Dict]):
        path.parent.mkdir(parents=True, exist_ok=True)
        with open(path, 'w', encoding='utf-8') as f:
            json.dump(data, f, ensure_ascii=False, indent=2)

# ==================== DeepSeek训练器 ====================
class DeepSeekTrainer:
    """适配DeepSeek MoE架构的LoRA训练"""

    def setup(self):
        """检查环境"""
        print("🔧 检查DeepSeek训练环境...")

        # 检查transformers版本（DeepSeek需要较新版本）
        try:
            import transformers
            print(f"✅ Transformers版本: {transformers.__version__}")
        except:
            subprocess.run([sys.executable, "-m", "pip", "install", "--upgrade", "transformers", "torch", "peft", "accelerate"])

        # 检查LLaMA-Factory
        try:
            import llamafactory
            print("✅ LLaMA-Factory就绪")
        except:
            print("⬇️ 安装LLaMA-Factory...")
            subprocess.run([sys.executable, "-m", "pip", "install", "llamafactory[metrics]"])

    def create_config(self):
        """创建DeepSeek专用配置（MoE适配）"""
        config = f"""
# DeepSeek MoE模型配置
model_name_or_path: {BASE_MODEL_PATH}
trust_remote_code: true

# DeepSeek使用特殊的template
template: deepseek
cutoff_len: 4096  # DeepSeek支持长上下文

# 数据
dataset_dir: {DATA_PATH}
dataset: smarthome_deepseek
max_samples: 3000

# 输出
output_dir: {ADAPTER_PATH}

# DeepSeek-V3/R1是MoE架构，使用更小的batch避免OOM
per_device_train_batch_size: 1
gradient_accumulation_steps: 8
learning_rate: 1e-4  # MoE模型使用稍低学习率
num_train_epochs: 2
lr_scheduler_type: cosine
warmup_ratio: 0.05

# 优化器 - DeepSeek推荐
optim: adamw_torch
bf16: true  # DeepSeek支持bf16

# LoRA配置 - 针对MoE微调
finetuning_type: lora
lora_rank: 32      # MoE模型rank不宜过大
lora_alpha: 64
lora_target: q_proj,v_proj,o_proj,gate_proj,up_proj,down_proj  # 覆盖关键线性层
lora_dropout: 0.05

# 保存
logging_steps: 5
save_steps: 50
save_total_limit: 3

# 导出
export_dir: {MERGED_MODEL_PATH}
"""
        config_path = PROJECT_ROOT / "training" / "ds_config.yaml"
        config_path.parent.mkdir(parents=True, exist_ok=True)
        with open(config_path, 'w', encoding='utf-8') as f:
            f.write(config)
        return config_path

    def train(self):
        """执行训练"""
        config = self.create_config()
        print(f"🚀 开始训练DeepSeek适配器...")
        print(f"基础模型: {BASE_MODEL_PATH}")
        print(f"适配器输出: {ADAPTER_PATH}")

        cmd = [sys.executable, "-m", "llamafactory.cli", "train", str(config)]

        # 如果是R1模型，可能需要特殊处理（推理模型）
        if "r1" in str(BASE_MODEL_PATH).lower():
            print("⚠️ 检测到DeepSeek-R1，启用推理模型微调模式...")
            # R1可能需要冻结部分层
            os.environ["DS_R1_MODE"] = "1"

        try:
            subprocess.run(cmd, cwd=str(PROJECT_ROOT), check=True)
            print("✅ 训练完成")
        except Exception as e:
            print(f"❌ 训练失败: {e}")
            print("尝试使用CPU或更小batch...")
            self._train_cpu_fallback()

    def _train_cpu_fallback(self):
        """CPU降级训练"""
        config_path = PROJECT_ROOT / "training" / "ds_config_cpu.yaml"
        with open(PROJECT_ROOT / "training" / "ds_config.yaml", 'r') as f:
            content = f.read()

        content = content.replace("bf16: true", "bf16: false")
        content = content.replace("per_device_train_batch_size: 1", "per_device_train_batch_size: 1")
        content += "\nquantization_bit: 4\n"

        with open(config_path, 'w') as f:
            f.write(content)

        subprocess.run([sys.executable, "-m", "llamafactory.cli", "train", str(config_path)])

    def merge(self):
        """合并权重"""
        print("🔀 合并DeepSeek权重...")

        merge_script = f"""
from peft import PeftModel
from transformers import AutoModelForCausalLM, AutoTokenizer
import torch

base = "{BASE_MODEL_PATH}"
adapter = "{ADAPTER_PATH}"
output = "{MERGED_MODEL_PATH}"

print(f"Loading DeepSeek from {{base}}...")
model = AutoModelForCausalLM.from_pretrained(
    base,
    torch_dtype=torch.bfloat16,
    device_map="auto",
    trust_remote_code=True
)
tokenizer = AutoTokenizer.from_pretrained(base, trust_remote_code=True)

print("Merging LoRA...")
model = PeftModel.from_pretrained(model, adapter)
model = model.merge_and_unload()

print(f"Saving to {{output}}...")
model.save_pretrained(output)
tokenizer.save_pretrained(output)
print("Done!")
"""
        script_path = PROJECT_ROOT / "merge_ds.py"
        with open(script_path, 'w', encoding='utf-8') as f:
            f.write(merge_script)

        subprocess.run([sys.executable, str(script_path)], check=True)
        print(f"✅ 合并完成: {MERGED_MODEL_PATH}")

# ==================== 部署与测试 ====================
class DeepSeekServer:
    def deploy(self):
        """启动DeepSeek服务"""
        print("🌐 启动DeepSeek智能家居服务...")

        # 检测是否有vLLM支持DeepSeek
        try:
            import vllm
            print("使用vLLM部署（高性能）...")
            self._deploy_vllm()
        except:
            print("使用TGI/Transformers部署...")
            self._deploy_transformers()

    def _deploy_vllm(self):
        cmd = [
            sys.executable, "-m", "vllm.entrypoints.openai.api_server",
            "--model", str(MERGED_MODEL_PATH),
            "--served-model-name", "smarthome-deepseek",
            "--port", "8000",
            "--max-model-len", "4096",
            "--tensor-parallel-size", "1",
            "--trust-remote-code"
        ]
        subprocess.run(cmd)

    def _deploy_transformers(self):
        """使用FastAPI简单部署（兼容性好）"""
        server_code = '''
from fastapi import FastAPI
from transformers import AutoModelForCausalLM, AutoTokenizer
import torch
import json
import re

app = FastAPI()
model_path = r"''' + str(MERGED_MODEL_PATH) + '''"

print("Loading DeepSeek...")
model = AutoModelForCausalLM.from_pretrained(
    model_path,
    torch_dtype=torch.bfloat16,
    device_map="auto",
    trust_remote_code=True
)
tokenizer = AutoTokenizer.from_pretrained(model_path, trust_remote_code=True)

@app.post("/v1/chat/completions")
async def chat(request: dict):
    messages = request.get("messages", [])

    # DeepSeek特殊prompt格式
    prompt = tokenizer.apply_chat_template(messages, tokenize=False, add_generation_prompt=True)
    inputs = tokenizer(prompt, return_tensors="pt").to(model.device)

    outputs = model.generate(
        **inputs,
        max_new_tokens=512,
        temperature=0.1,  # 低温度保证JSON确定性
        do_sample=True
    )

    response = tokenizer.decode(outputs[0][inputs.input_ids.shape[1]:], skip_special_tokens=True)

    # 提取JSON
    try:
        json_match = re.search(r'\\{.*\\}', response, re.DOTALL)
        if json_match:
            parsed = json.loads(json_match.group())
            return {"choices": [{"message": {"content": json.dumps(parsed)}}]}
    except:
        pass

    return {"choices": [{"message": {"content": response}}]}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
'''
        server_path = PROJECT_ROOT / "ds_server.py"
        with open(server_path, 'w', encoding='utf-8') as f:
            f.write(server_code)

        print(f"启动服务: {server_path}")
        subprocess.run([sys.executable, str(server_path)])

# ==================== 主流程 ====================
def main():
    parser = argparse.ArgumentParser(description="DeepSeek智能家居适配器")
    parser.add_argument("command", choices=["generate", "train", "merge", "serve", "all"])
    parser.add_argument("--model-path", type=str, help="手动指定DeepSeek路径")

    args = parser.parse_args()

    global BASE_MODEL_PATH
    if args.model_path:
        BASE_MODEL_PATH = Path(args.model_path)

    # 创建目录
    for p in [PROJECT_ROOT, DATA_PATH, ADAPTER_PATH.parent]:
        p.mkdir(parents=True, exist_ok=True)

    if args.command == "generate":
        DeepSeekDataGenerator().generate(1500)
    elif args.command == "train":
        trainer = DeepSeekTrainer()
        trainer.setup()
        trainer.train()
    elif args.command == "merge":
        DeepSeekTrainer().merge()
    elif args.command == "serve":
        DeepSeekServer().deploy()
    elif args.command == "all":
        # 全流程
        DeepSeekDataGenerator().generate(1500)
        trainer = DeepSeekTrainer()
        trainer.setup()
        trainer.train()
        trainer.merge()
        print("\n✅ 全部完成！运行 'python ds_trainer_complete.py serve' 启动服务")

if __name__ == "__main__":
    main()
