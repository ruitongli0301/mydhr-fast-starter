#!/usr/bin/env python3
"""将项目内的 workbuddy-hr-ccpm 技能链接/安装到当前用户的 WorkBuddy 全局技能目录 (~/.workbuddy/skills/)。"""
import os
import shutil
from pathlib import Path

SRC = Path(__file__).resolve().parent.parent / ".workbuddy" / "skills" / "workbuddy-hr-ccpm"
DST_DIR = Path.home() / ".workbuddy" / "skills"
DST = DST_DIR / "workbuddy-hr-ccpm"


def main():
    if not SRC.exists():
        raise SystemExit(f"❌ 未找到源技能目录: {SRC}")
    DST_DIR.mkdir(parents=True, exist_ok=True)
    if DST.is_symlink() or DST.exists():
        if DST.is_symlink() or DST.is_file():
            DST.unlink()
        else:
            shutil.rmtree(DST)
    try:
        os.symlink(SRC, DST)
        mode = "软链接 (git pull 后自动同步更新)"
    except OSError:
        shutil.copytree(SRC, DST)
        mode = "目录复制"
    print(f"✅ 已安装到 WorkBuddy 全局技能目录: {DST} [{mode}]")
    print("👉 请重启或刷新 WorkBuddy 客户端，即可在「专家·技能·连接器 → 已安装技能」中看到 workbuddy-hr-ccpm。")


if __name__ == "__main__":
    main()
