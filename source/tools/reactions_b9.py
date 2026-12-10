# -*- coding: utf-8 -*-
"""
条件分支补充（批次 9，2026-12-10）：同一反应物对在温度 / 浓度 / 过量条件下
生成不同产物的教材经典情形。约定同 reactions_extra.R。
"""
from reactions_extra import R

_G = [
    # 钠的氧化：常温 vs 点燃
    R(["Na", "O2"], ["Na2O"], conditions="常温", tags=["条件分支"]),
    R(["Na", "O2"], ["Na2O2"], conditions="点燃", tags=["条件分支"]),

    # 氯与碱：冷 vs 热
    R(["Cl2", "NaOH"], ["NaCl", "NaClO", "H2O"], conditions="冷", tags=["条件分支"]),
    R(["Cl2", "NaOH"], ["NaCl", "NaClO3", "H2O"], conditions="热", tags=["条件分支"]),
    R(["Cl2", "KOH"], ["KCl", "KClO", "H2O"], conditions="冷", tags=["条件分支"]),
    R(["Cl2", "KOH"], ["KCl", "KClO3", "H2O"], conditions="热", tags=["条件分支"]),

    # 铁与稀硝酸：酸过量 vs 铁过量
    R(["Fe", "HNO3"], ["Fe(NO3)3", "NO", "H2O"], conditions="稀硝酸/酸过量",
      tags=["条件分支"]),
    R(["Fe", "HNO3"], ["Fe(NO3)2", "NO", "H2O"], conditions="稀硝酸/铁过量",
      tags=["条件分支"]),

    # 碳的燃烧：氧气充足 vs 不足
    R(["C", "O2"], ["CO2"], conditions="氧气充足", tags=["条件分支"]),
    R(["C", "O2"], ["CO"], conditions="氧气不足", tags=["条件分支"]),

    # 偏铝酸钠与盐酸：少量 vs 过量
    R(["NaAlO2", "HCl", "H2O"], ["Al(OH)3", "NaCl"], conditions="盐酸少量",
      tags=["条件分支"]),
    R(["NaAlO2", "HCl"], ["AlCl3", "NaCl", "H2O"], conditions="盐酸过量",
      tags=["条件分支"]),

    # 氢氧化钙与二氧化碳：少量 vs 过量
    R(["Ca(OH)2", "CO2"], ["CaCO3", "H2O"], conditions="二氧化碳少量",
      tags=["条件分支"]),
    R(["Ca(OH)2", "CO2"], ["Ca(HCO3)2"], conditions="二氧化碳过量",
      tags=["条件分支"]),

    # 氨的氧化：催化氧化 vs 纯氧燃烧
    R(["NH3", "O2"], ["NO", "H2O"], conditions="催化剂/加热", tags=["条件分支"]),
    R(["NH3", "O2"], ["N2", "H2O"], conditions="纯氧/点燃", tags=["条件分支"]),
]

EXTRA_REACTIONS = _G
