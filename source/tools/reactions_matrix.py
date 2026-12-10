# -*- coding: utf-8 -*-
"""
复分解穷举生成器（批次 matrix，2026-12-10）。

不依赖任何教材原文：用「可溶盐 × 可溶盐 / 可溶盐 × 强碱」按化合价拼化学式，
用中学溶解性表判定沉淀，再交给 chem_balance 配平；只保留有沉淀/气体产物的反应。
双水解（Fe3+/Al3+ 与 CO3^2-、S^2-、SO3^2- 等）显式排除，避免生成错误产物。
"""
import chem_balance  # noqa: F401  (确保生成器与配平器在同一环境)
from reactions_extra import R

_POLY = {"SO4", "NO3", "CO3", "OH", "SO3", "HCO3", "HSO4", "PO4",
         "ClO", "ClO3", "MnO4", "CH3COO", "NH4"}

CAT = [("Na", 1), ("K", 1), ("NH4", 1), ("Mg", 2), ("Ca", 2), ("Ba", 2),
       ("Cu", 2), ("Fe", 2), ("Fe", 3), ("Zn", 2), ("Al", 3), ("Ag", 1),
       ("Pb", 2), ("Mn", 2), ("Ni", 2), ("Co", 2), ("Cd", 2), ("Sn", 2)]
AN = [("Cl", 1), ("NO3", 1), ("SO4", 2), ("CO3", 2), ("SO3", 2), ("S", 2),
      ("CH3COO", 1), ("F", 1), ("Br", 1), ("I", 1), ("PO4", 3), ("HCO3", 1)]


def _lcm(a, b):
    x, y = a, b
    while y:
        x, y = y, x % y
    return a * b // x


def _part(sym, n):
    if n == 1:
        return sym
    return ("(" + sym + ")" if sym in _POLY else sym) + str(n)


def _formula(cat, an):
    n = _lcm(cat[1], an[1])
    return _part(cat[0], n // cat[1]) + _part(an[0], n // an[1])


def _soluble(cat, an):
    c, a = cat[0], an[0]
    if a == "NO3":
        return True
    if a == "Cl":
        return c not in ("Ag", "Pb")
    if a == "SO4":
        return c not in ("Ba", "Pb")
    if a == "CH3COO":
        return True
    if a == "F":
        return c not in ("Ca", "Mg", "Ba", "Pb")
    if a == "Br":
        return c not in ("Ag", "Pb")
    if a == "I":
        # CuI₂ / FeI₃ 不存在（Cu²⁺、Fe³⁺ 会把 I⁻ 氧化），不进盐池
        return c not in ("Ag", "Pb", "Cu") and not (c == "Fe" and cat[1] == 3)
    if a == "HCO3":
        # 只有碱金属、铵与碱土金属存在碳酸氢盐，重金属碳酸氢盐不存在
        return c in ("Na", "K", "NH4", "Ca", "Mg", "Ba")
    # 碳酸盐 / 亚硫酸盐 / 硫化物 / 磷酸盐：只有钠钾铵可溶
    return c in ("Na", "K", "NH4")


def _insoluble(cat, an):
    c, a = cat[0], an[0]
    if a in ("Cl",):
        return c in ("Ag", "Pb")
    if a == "SO4":
        return c in ("Ba", "Pb")
    if a == "F":
        return c in ("Ca", "Mg", "Ba", "Pb")
    if a in ("Br", "I"):
        return c in ("Ag", "Pb")
    if a in ("CO3", "SO3", "PO4"):
        return c not in ("Na", "K", "NH4")
    if a == "S":
        # BaS 易溶，不作为沉淀；CaS 会水解
        return c not in ("Na", "K", "NH4", "Ba", "Ca")
    if a == "OH":
        return c not in ("Na", "K", "Ba")
    return False


def _redox_pair(cat, an):
    """会走氧化还原、不能按复分解写的组合。"""
    if cat[0] == "Fe" and cat[1] == 3 and an[0] == "I":
        return True
    if cat[0] == "Cu" and an[0] == "I":
        return True
    return False


def _double_hydrolysis(cat, an):
    """Fe3+/Al3+ 与弱酸根发生双水解，不能按复分解写。"""
    return cat[0] in ("Fe", "Al") and an[0] in ("CO3", "SO3", "S", "HCO3")


_G = []
_salts = []
for _cat in CAT:
    for _an in AN:
        if _soluble(_cat, _an):
            _salts.append((_cat, _an, _formula(_cat, _an)))

# 一、可溶盐 + 可溶盐（至少一边生成沉淀）
_seen = set()
for i in range(len(_salts)):
    for j in range(i + 1, len(_salts)):
        c1, a1, s1 = _salts[i]
        c2, a2, s2 = _salts[j]
        p1, p2 = _formula(c1, a2), _formula(c2, a1)
        if p1 == p2:
            continue
        ins1, ins2 = _insoluble(c1, a2), _insoluble(c2, a1)
        if not (ins1 or ins2):
            continue
        if _double_hydrolysis(c1, a2) or _double_hydrolysis(c2, a1):
            continue
        # 产物不能是重金属碳酸氢盐（不存在）
        if a2[0] == "HCO3" and not ins1 and c1[0] not in ("Na", "K", "NH4", "Ca", "Mg", "Ba"):
            continue
        if a1[0] == "HCO3" and not ins2 and c2[0] not in ("Na", "K", "NH4", "Ca", "Mg", "Ba"):
            continue
        if _redox_pair(c1, a2) or _redox_pair(c2, a1):
            continue
        # Ag⁺ 会氧化 Sn²⁺，不能按复分解写
        if {c1[0], c2[0]} == {"Ag", "Sn"}:
            continue
        key = tuple(sorted([s1, s2]))
        if key in _seen:
            continue
        _seen.add(key)
        _G.append(R([s1, s2], [p1, p2], tags=["复分解", "沉淀"]))

# 二、可溶盐 + 强碱（生成难溶氢氧化物）
for _base in [("Na", 1, "NaOH"), ("K", 1, "KOH"),
              ("Ba", 2, "Ba(OH)2"), ("Ca", 2, "Ca(OH)2")]:
    bc = (_base[0], _base[1])
    for _cat, _an, _salt in _salts:
        if _an[0] == "HCO3":
            continue          # 碳酸氢盐与碱会中和成碳酸盐，产物模型不同，单独手写
        if _cat[0] in ("Na", "K", "NH4", "Ba", "Ca"):
            continue
        if _cat[0] == "Ag":
            continue          # Ag+ + OH- 生成 Ag2O，不走复分解
        if not _insoluble(_cat, ("OH", 1)):
            continue
        _G.append(R([_salt, _base[2]],
                    [_formula(bc, _an), _formula(_cat, ("OH", 1))],
                    tags=["复分解", "沉淀"]))

# 三、金属 + 盐溶液置换（活动性顺序：Mg > Al > Zn > Fe > Sn > Pb > Cu > Ag）
_ACT = ["Mg", "Al", "Zn", "Fe", "Sn", "Pb", "Cu", "Ag"]
_VAL = {"Mg": 2, "Al": 3, "Zn": 2, "Fe": 2, "Sn": 2, "Pb": 2, "Cu": 2, "Ag": 1}
_ANIONS = [("NO3", 1), ("SO4", 2), ("Cl", 1)]
for _m in ["Mg", "Al", "Zn", "Fe", "Sn"]:
    mc = (_m, _VAL[_m])
    for _c in ["Cu", "Ag", "Pb", "Fe", "Sn", "Zn"]:
        if _ACT.index(_m) >= _ACT.index(_c):
            continue
        for _an in _ANIONS:
            _salt = _formula((_c, _VAL[_c]), _an)
            if not _soluble((_c, _VAL[_c]), _an):
                continue
            _G.append(R([_m, _salt], [_formula(mc, _an), _c], tags=["置换"]))

# 四、碱性氧化物 + 酸
_ACIDS = [("HCl", "Cl", 1), ("H2SO4", "SO4", 2), ("HNO3", "NO3", 1)]
_OXIDES = [("Na", 1), ("K", 1), ("Ca", 2), ("Ba", 2), ("Mg", 2), ("Cu", 2),
           ("Fe", 2), ("Fe", 3), ("Al", 3), ("Zn", 2), ("Ni", 2), ("Pb", 2)]
for _cat in _OXIDES:
    for _acid, _an, _av in _ACIDS:
        if _cat[0] in ("Fe", "Ni") and _av == 1 and _acid == "HNO3":
            continue        # 稀硝酸会把 Fe2+/Ni2+ 继续氧化，不走复分解
        _G.append(R([_formula(_cat, ("O", 2)), _acid],
                    [_formula(_cat, (_an, _av)), "H2O"],
                    tags=["氧化物", "复分解"]))

# 五、强酸 + 弱酸盐（强酸制弱酸）
for _acid, _an, _av in _ACIDS:
    _G += [
        R([_formula(("Na", 1), ("CO3", 2)), _acid],
          [_formula(("Na", 1), (_an, _av)), "H2O", "CO2"], tags=["复分解", "气体"]),
        R([_formula(("Na", 1), ("HCO3", 1)), _acid],
          [_formula(("Na", 1), (_an, _av)), "H2O", "CO2"], tags=["复分解", "气体"]),
        R([_formula(("Na", 1), ("SO3", 2)), _acid],
          [_formula(("Na", 1), (_an, _av)), "H2O", "SO2"], tags=["复分解", "气体"]),
        R([_formula(("Na", 1), ("S", 2)), _acid],
          [_formula(("Na", 1), (_an, _av)), "H2S"], tags=["复分解", "气体"]),
        R([_formula(("Na", 1), ("SiO3", 2)), _acid],
          [_formula(("Na", 1), (_an, _av)), "H2SiO3"], tags=["复分解", "沉淀"]),
        R([_formula(("Na", 1), ("ClO", 1)), _acid],
          [_formula(("Na", 1), (_an, _av)), "HClO"], tags=["复分解"]),
    ]

EXTRA_REACTIONS = _G
