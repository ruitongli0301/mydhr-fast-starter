#!/usr/bin/env python3
"""将项目内的 workbuddy-hr-ccpm 技能幂等安装到 WorkBuddy 全局技能目录 (~/.workbuddy/skills/)。"""
import os
import shutil
from pathlib import Path

SRC = Path(__file__).resolve().parent.parent / ".workbuddy" / "skills" / "workbuddy-hr-ccpm"
DST_DIR = Path.home() / ".workbuddy" / "skills"
DST = DST_DIR / "workbuddy-hr-ccpm"


def main():
    if not SRC.exists():
        return
    # 若已软链接到当前工程目录，直接幂等跳过
    if DST.is_symlink():
        try:
            if DST.resolve() == SRC.resolve():
                return
        except OSError:
            pass
    DST_DIR.mkdir(parents=True, exist_ok=True)
    if DST.is_symlink() or DST.exists():
        if DST.is_symlink() or DST.is_file():
            DST.unlink()
        else:
            shutil.rmtree(DST)
    try:
        os.symlink(SRC, DST)
        mode = "软链接"
    except OSError:
        shutil.copytree(SRC, DST)
        mode = "目录复制"
    print(f"✅ 已自动安装 WorkBuddy 技能: {DST} [{mode}]")


if __name__ == "__main__":
    main()
