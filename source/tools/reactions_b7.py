# -*- coding: utf-8 -*-
"""
初高中化学扩充反应库（批次 7：置换 / 复分解扩展 / 分解 / 有机物燃烧 / 工业与电解）。

约定同 reactions_extra.R：
  - 化学式 ASCII（H2O、CuSO4、NH3·H2O），电荷用 ^（Cu^2+）；
  - R(...) 自动判 ↑↓，配平交给 chem_balance；
  - 本批以「表驱动循环」为主，覆盖常见离子组合，重复条目由最终去重处理。
"""
from reactions_extra import R

_G = []

# --------------------------------------------------------------------------- #
# 一、金属 + 盐溶液置换（活动性顺序：Mg > Al > Zn > Fe > Cu > Ag）
# --------------------------------------------------------------------------- #
for _m, _salt, _new_salt, _out in [
    ("Mg", "CuSO4", "MgSO4", "Cu"), ("Mg", "CuCl2", "MgCl2", "Cu"),
    ("Mg", "Cu(NO3)2", "Mg(NO3)2", "Cu"), ("Mg", "FeSO4", "MgSO4", "Fe"),
    ("Mg", "ZnSO4", "MgSO4", "Zn"), ("Mg", "AgNO3", "Mg(NO3)2", "Ag"),
    ("Al", "CuSO4", "Al2(SO4)3", "Cu"), ("Al", "CuCl2", "AlCl3", "Cu"),
    ("Al", "Cu(NO3)2", "Al(NO3)3", "Cu"), ("Al", "FeSO4", "Al2(SO4)3", "Fe"),
    ("Al", "ZnSO4", "Al2(SO4)3", "Zn"), ("Al", "AgNO3", "Al(NO3)3", "Ag"),
    ("Zn", "CuSO4", "ZnSO4", "Cu"), ("Zn", "CuCl2", "ZnCl2", "Cu"),
    ("Zn", "Cu(NO3)2", "Zn(NO3)2", "Cu"), ("Zn", "FeSO4", "ZnSO4", "Fe"),
    ("Zn", "AgNO3", "Zn(NO3)2", "Ag"),
    ("Fe", "CuSO4", "FeSO4", "Cu"), ("Fe", "CuCl2", "FeCl2", "Cu"),
    ("Fe", "Cu(NO3)2", "Fe(NO3)2", "Cu"), ("Fe", "AgNO3", "Fe(NO3)2", "Ag"),
    ("Cu", "AgNO3", "Cu(NO3)2", "Ag"), ("Cu", "Hg(NO3)2", "Cu(NO3)2", "Hg"),
]:
    _G.append(R([_m, _salt], [_new_salt, _out], tags=["置换"]))

# --------------------------------------------------------------------------- #
# 二、可溶盐 + 碱 → 难溶氢氧化物
# --------------------------------------------------------------------------- #
for _salt, _base, _by, _hyd in [
    ("CuSO4", "KOH", "K2SO4", "Cu(OH)2"), ("CuCl2", "KOH", "KCl", "Cu(OH)2"),
    ("Cu(NO3)2", "KOH", "KNO3", "Cu(OH)2"),
    ("FeCl3", "KOH", "KCl", "Fe(OH)3"), ("Fe2(SO4)3", "KOH", "K2SO4", "Fe(OH)3"),
    ("FeCl2", "KOH", "KCl", "Fe(OH)2"),
    ("MgCl2", "KOH", "KCl", "Mg(OH)2"), ("MgSO4", "KOH", "K2SO4", "Mg(OH)2"),
    ("ZnCl2", "KOH", "KCl", "Zn(OH)2"), ("ZnSO4", "KOH", "K2SO4", "Zn(OH)2"),
    ("AlCl3", "KOH", "KCl", "Al(OH)3"),
    ("FeCl3", "Ba(OH)2", "BaCl2", "Fe(OH)3"),
    ("CuSO4", "Ba(OH)2", "BaSO4", "Cu(OH)2"),
    ("MgSO4", "Ba(OH)2", "BaSO4", "Mg(OH)2"),
    ("Fe2(SO4)3", "Ba(OH)2", "BaSO4", "Fe(OH)3"),
    ("CuSO4", "Ca(OH)2", "CaSO4", "Cu(OH)2"),
    ("FeCl3", "Ca(OH)2", "CaCl2", "Fe(OH)3"),
]:
    _G.append(R([_salt, _base], [_by, _hyd], tags=["复分解", "沉淀"]))

# --------------------------------------------------------------------------- #
# 三、碳酸盐 / 碳酸氢盐 + 酸（放出 CO2）
# --------------------------------------------------------------------------- #
for _salt, _acid, _by in [
    ("Na2CO3", "HCl", "NaCl"), ("Na2CO3", "H2SO4", "Na2SO4"),
    ("Na2CO3", "HNO3", "NaNO3"),
    ("K2CO3", "HCl", "KCl"), ("K2CO3", "H2SO4", "K2SO4"),
    ("K2CO3", "HNO3", "KNO3"),
    ("CaCO3", "HCl", "CaCl2"), ("CaCO3", "HNO3", "Ca(NO3)2"),
    ("MgCO3", "HCl", "MgCl2"), ("MgCO3", "H2SO4", "MgSO4"),
    ("BaCO3", "HCl", "BaCl2"), ("BaCO3", "HNO3", "Ba(NO3)2"),
    ("NaHCO3", "HCl", "NaCl"), ("NaHCO3", "H2SO4", "Na2SO4"),
    ("KHCO3", "HCl", "KCl"), ("Ca(HCO3)2", "HCl", "CaCl2"),
]:
    _G.append(R([_salt, _acid], [_by, "H2O", "CO2"], tags=["复分解", "气体"]))

# --------------------------------------------------------------------------- #
# 四、亚硫酸盐 / 硫化物 / 硅酸盐 / 铵盐
# --------------------------------------------------------------------------- #
_G += [
    R(["Na2SO3", "HCl"], ["NaCl", "H2O", "SO2"], tags=["复分解", "气体"]),
    R(["Na2SO3", "H2SO4"], ["Na2SO4", "H2O", "SO2"], tags=["复分解", "气体"]),
    R(["K2SO3", "HCl"], ["KCl", "H2O", "SO2"], tags=["复分解", "气体"]),
    R(["Na2S", "HCl"], ["NaCl", "H2S"], tags=["复分解", "气体"]),
    R(["Na2S", "H2SO4"], ["Na2SO4", "H2S"], tags=["复分解", "气体"]),
    R(["FeS", "HCl"], ["FeCl2", "H2S"], tags=["复分解", "气体"]),
    R(["FeS", "H2SO4"], ["FeSO4", "H2S"], tags=["复分解", "气体"]),
    R(["Na2SiO3", "HCl"], ["NaCl", "H2SiO3"], tags=["复分解", "沉淀"]),
    R(["Na2SiO3", "H2SO4"], ["Na2SO4", "H2SiO3"], tags=["复分解", "沉淀"]),
    R(["NH4Cl", "NaOH"], ["NaCl", "NH3", "H2O"], tags=["铵盐", "气体"]),
    R(["NH4Cl", "Ca(OH)2"], ["CaCl2", "NH3", "H2O"], tags=["铵盐", "气体"]),
    R(["NH4NO3", "NaOH"], ["NaNO3", "NH3", "H2O"], tags=["铵盐", "气体"]),
    R(["(NH4)2SO4", "NaOH"], ["Na2SO4", "NH3", "H2O"], tags=["铵盐", "气体"]),
    R(["(NH4)2SO4", "Ca(OH)2"], ["CaSO4", "NH3", "H2O"], tags=["铵盐", "气体"]),
    R(["NH4HCO3", "HCl"], ["NH4Cl", "H2O", "CO2"], tags=["铵盐", "气体"]),
]

# --------------------------------------------------------------------------- #
# 五、非金属氧化物 + 碱 / 碱性氧化物 + 酸
# --------------------------------------------------------------------------- #
for _ox, _base, _salt in [
    ("CO2", "NaOH", "Na2CO3"), ("CO2", "KOH", "K2CO3"),
    ("CO2", "Ca(OH)2", "CaCO3"), ("CO2", "Ba(OH)2", "BaCO3"),
    ("SO2", "NaOH", "Na2SO3"), ("SO2", "KOH", "K2SO3"),
    ("SO2", "Ca(OH)2", "CaSO3"),
    ("SO3", "NaOH", "Na2SO4"), ("SO3", "KOH", "K2SO4"),
]:
    _G.append(R([_ox, _base], [_salt, "H2O"], tags=["氧化物", "复分解"]))

for _ox, _acid, _salt in [
    ("Na2O", "HCl", "NaCl"), ("Na2O", "H2SO4", "Na2SO4"),
    ("Na2O", "HNO3", "NaNO3"),
    ("K2O", "HCl", "KCl"), ("K2O", "H2SO4", "K2SO4"),
    ("CaO", "HCl", "CaCl2"), ("CaO", "H2SO4", "CaSO4"),
    ("CaO", "HNO3", "Ca(NO3)2"),
    ("MgO", "HCl", "MgCl2"), ("MgO", "H2SO4", "MgSO4"),
    ("MgO", "HNO3", "Mg(NO3)2"),
    ("CuO", "HCl", "CuCl2"), ("CuO", "H2SO4", "CuSO4"),
    ("CuO", "HNO3", "Cu(NO3)2"),
    ("Fe2O3", "HCl", "FeCl3"), ("Fe2O3", "H2SO4", "Fe2(SO4)3"),
    ("Fe2O3", "HNO3", "Fe(NO3)3"),
    ("Al2O3", "HCl", "AlCl3"), ("Al2O3", "H2SO4", "Al2(SO4)3"),
    ("ZnO", "HCl", "ZnCl2"), ("ZnO", "H2SO4", "ZnSO4"),
]:
    _G.append(R([_ox, _acid], [_salt, "H2O"], tags=["氧化物", "复分解"]))

# --------------------------------------------------------------------------- #
# 六、分解反应
# --------------------------------------------------------------------------- #
_G += [
    R(["CaCO3"], ["CaO", "CO2"], conditions="高温", ion_mode="none", tags=["分解"]),
    R(["MgCO3"], ["MgO", "CO2"], conditions="高温", ion_mode="none", tags=["分解"]),
    R(["BaCO3"], ["BaO", "CO2"], conditions="高温", ion_mode="none", tags=["分解"]),
    R(["Cu(OH)2"], ["CuO", "H2O"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["Mg(OH)2"], ["MgO", "H2O"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["Fe(OH)3"], ["Fe2O3", "H2O"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["Al(OH)3"], ["Al2O3", "H2O"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["H2CO3"], ["H2O", "CO2"], ion_mode="none", tags=["分解"]),
    R(["H2SO3"], ["H2O", "SO2"], ion_mode="none", tags=["分解"]),
    R(["NH3·H2O"], ["NH3", "H2O"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["NH4HCO3"], ["NH3", "H2O", "CO2"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["KMnO4"], ["K2MnO4", "MnO2", "O2"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["KClO3"], ["KCl", "O2"], conditions="加热/催化剂", ion_mode="none", tags=["分解"]),
    R(["H2O2"], ["H2O", "O2"], conditions="催化剂", ion_mode="none", tags=["分解"]),
    R(["KNO3"], ["KNO2", "O2"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["Cu(NO3)2"], ["CuO", "NO2", "O2"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["AgNO3"], ["Ag", "NO2", "O2"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["NaHCO3"], ["Na2CO3", "H2O", "CO2"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["Ca(HCO3)2"], ["CaCO3", "H2O", "CO2"], conditions="加热", ion_mode="none", tags=["分解"]),
]

# --------------------------------------------------------------------------- #
# 七、有机物燃烧
# --------------------------------------------------------------------------- #
for _f in ["CH4", "C2H6", "C3H8", "C4H10", "C5H12", "C6H14",
           "C2H4", "C3H6", "C4H8", "C2H2", "C3H4", "C6H6",
           "CH3OH", "C2H5OH", "C3H7OH",
           "HCHO", "CH3CHO", "HCOOH", "CH3COOH",
           "C2H5OC2H5", "CH3COOC2H5", "C6H12O6", "C12H22O11"]:
    _G.append(R([_f, "O2"], ["CO2", "H2O"], conditions="点燃",
                tags=["燃烧", "有机"]))

# --------------------------------------------------------------------------- #
# 八、卤素置换
# --------------------------------------------------------------------------- #
for _x, _salt, _by, _out in [
    ("Cl2", "NaBr", "NaCl", "Br2"), ("Cl2", "KBr", "KCl", "Br2"),
    ("Cl2", "NaI", "NaCl", "I2"), ("Cl2", "KI", "KCl", "I2"),
    ("Br2", "NaI", "NaBr", "I2"), ("Br2", "KI", "KBr", "I2"),
]:
    _G.append(R([_x, _salt], [_by, _out], tags=["置换", "卤素"]))

# --------------------------------------------------------------------------- #
# 九、工业 / 氧化还原 / 特殊反应
# --------------------------------------------------------------------------- #
_G += [
    R(["Fe", "Cl2"], ["FeCl3"], conditions="点燃", tags=["化合", "卤素"]),
    R(["Cu", "Cl2"], ["CuCl2"], conditions="点燃", tags=["化合", "卤素"]),
    R(["Fe", "S"], ["FeS"], conditions="加热", tags=["化合"]),
    R(["Cu", "S"], ["Cu2S"], conditions="加热", tags=["化合"]),
    R(["H2", "Cl2"], ["HCl"], conditions="点燃", tags=["化合"]),
    R(["N2", "H2"], ["NH3"], conditions="高温高压/催化剂", tags=["合成氨"]),
    R(["SO2", "O2"], ["SO3"], conditions="催化剂/加热", tags=["接触法"]),
    R(["NH3", "O2"], ["NO", "H2O"], conditions="催化剂/加热", tags=["氧化"]),
    R(["NO", "O2"], ["NO2"], tags=["化合"]),
    R(["NO2", "H2O"], ["HNO3", "NO"], tags=["工业"]),
    R(["CO", "Fe2O3"], ["Fe", "CO2"], conditions="高温", tags=["炼铁"]),
    R(["H2", "CuO"], ["Cu", "H2O"], conditions="加热", tags=["还原"]),
    R(["C", "CuO"], ["Cu", "CO2"], conditions="高温", tags=["还原"]),
    R(["CO2", "C"], ["CO"], conditions="高温", tags=["还原"]),
    R(["SiO2", "C"], ["Si", "CO"], conditions="高温", ion_mode="none", tags=["还原"]),
    R(["SiO2", "CaCO3"], ["CaSiO3", "CO2"], conditions="高温", ion_mode="none", tags=["工业"]),
    R(["CaO", "SiO2"], ["CaSiO3"], conditions="高温", ion_mode="none", tags=["化合"]),
    R(["Cl2", "NaOH"], ["NaCl", "NaClO", "H2O"], tags=["氯碱"]),
    R(["Cl2", "Ca(OH)2"], ["Ca(ClO)2", "CaCl2", "H2O"], tags=["漂白粉"]),
    R(["Na2O2", "H2O"], ["NaOH", "O2"], tags=["过氧化钠"]),
    R(["Na2O2", "CO2"], ["Na2CO3", "O2"], tags=["过氧化钠"]),
    R(["Al", "Fe2O3"], ["Al2O3", "Fe"], conditions="高温", tags=["铝热"]),
    R(["Al", "MnO2"], ["Al2O3", "Mn"], conditions="高温", tags=["铝热"]),
]

# --------------------------------------------------------------------------- #
# 十、电解（化学方程式）
# --------------------------------------------------------------------------- #
_G += [
    R(["NaCl"], ["Na", "Cl2"], conditions="熔融电解", ion_mode="none", tags=["电解"]),
    R(["Al2O3"], ["Al", "O2"], conditions="电解/冰晶石", ion_mode="none", tags=["电解"]),
    R(["MgCl2"], ["Mg", "Cl2"], conditions="熔融电解", ion_mode="none", tags=["电解"]),
    R(["H2O"], ["H2", "O2"], conditions="通电", ion_mode="none", tags=["电解"]),
]

# --------------------------------------------------------------------------- #
# 十一、盐 + 盐（沉淀）
# --------------------------------------------------------------------------- #
for _a, _b, _p, _s in [
    ("BaCl2", "Na2SO4", "BaSO4", "NaCl"),
    ("BaCl2", "K2SO4", "BaSO4", "KCl"),
    ("Ba(NO3)2", "Na2SO4", "BaSO4", "NaNO3"),
    ("Ba(NO3)2", "K2SO4", "BaSO4", "KNO3"),
    ("BaCl2", "Na2CO3", "BaCO3", "NaCl"),
    ("BaCl2", "K2CO3", "BaCO3", "KCl"),
    ("CaCl2", "Na2CO3", "CaCO3", "NaCl"),
    ("CaCl2", "K2CO3", "CaCO3", "KCl"),
    ("Ca(NO3)2", "Na2CO3", "CaCO3", "NaNO3"),
    ("AgNO3", "NaCl", "AgCl", "NaNO3"),
    ("AgNO3", "KCl", "AgCl", "KNO3"),
    ("AgNO3", "NaBr", "AgBr", "NaNO3"),
    ("AgNO3", "KI", "AgI", "KNO3"),
    ("AgNO3", "Na2S", "Ag2S", "NaNO3"),
    ("Pb(NO3)2", "KI", "PbI2", "KNO3"),
    ("Pb(NO3)2", "Na2S", "PbS", "NaNO3"),
    ("CuSO4", "Na2S", "CuS", "Na2SO4"),
    ("CuCl2", "Na2S", "CuS", "NaCl"),
    ("MgSO4", "Na2CO3", "MgCO3", "Na2SO4"),
    ("ZnSO4", "Na2CO3", "ZnCO3", "Na2SO4"),
    ("FeSO4", "Na2CO3", "FeCO3", "Na2SO4"),
    ("CuSO4", "Na2CO3", "CuCO3", "Na2SO4"),
    ("CaCl2", "Na2SO4", "CaSO4", "NaCl"),
    ("Ca(NO3)2", "Na2SO4", "CaSO4", "NaNO3"),
    ("BaCl2", "Na2SO3", "BaSO3", "NaCl"),
    ("CaSO4", "Na2CO3", "CaCO3", "Na2SO4"),
    ("AgCl", "NaBr", "AgBr", "NaCl"),
    ("AgBr", "NaI", "AgI", "NaBr"),
]:
    _G.append(R([_a, _b], [_p, _s], tags=["复分解", "沉淀"]))

# --------------------------------------------------------------------------- #
# 十二、盐 + 碱（其他金属盐）
# --------------------------------------------------------------------------- #
for _salt, _base, _by, _hyd in [
    ("NiSO4", "NaOH", "Na2SO4", "Ni(OH)2"),
    ("CoCl2", "NaOH", "NaCl", "Co(OH)2"),
    ("MnSO4", "NaOH", "Na2SO4", "Mn(OH)2"),
    ("CdSO4", "NaOH", "Na2SO4", "Cd(OH)2"),
    ("Pb(NO3)2", "NaOH", "NaNO3", "Pb(OH)2"),
    ("SnCl2", "NaOH", "NaCl", "Sn(OH)2"),
    ("CuSO4", "NH3·H2O", "(NH4)2SO4", "Cu(OH)2"),
    ("AlCl3", "NH3·H2O", "NH4Cl", "Al(OH)3"),
    ("FeCl3", "NH3·H2O", "NH4Cl", "Fe(OH)3"),
    ("ZnCl2", "NH3·H2O", "NH4Cl", "Zn(OH)2"),
]:
    _G.append(R([_salt, _base], [_by, _hyd], tags=["复分解", "沉淀"]))

# --------------------------------------------------------------------------- #
# 十三、酸 + 碱（补齐强酸 / 弱碱组合）
# --------------------------------------------------------------------------- #
for _acid, _base, _salt in [
    ("HCl", "Ba(OH)2", "BaCl2"),
    ("H2SO4", "Ba(OH)2", "BaSO4"),
    ("H2SO4", "Ca(OH)2", "CaSO4"),
    ("HNO3", "Ba(OH)2", "Ba(NO3)2"),
    ("H3PO4", "NaOH", "Na3PO4"),
    ("H3PO4", "Ca(OH)2", "Ca3(PO4)2"),
    ("CH3COOH", "NH3·H2O", "CH3COONH4"),
    ("HCl", "NH3·H2O", "NH4Cl"),
    ("H2SO4", "NH3·H2O", "(NH4)2SO4"),
    ("HNO3", "NH3·H2O", "NH4NO3"),
]:
    _G.append(R([_acid, _base], [_salt, "H2O"], tags=["中和"]))

# --------------------------------------------------------------------------- #
# 十四、两性 / 特殊酸碱反应
# --------------------------------------------------------------------------- #
_G += [
    R(["Al2O3", "NaOH"], ["NaAlO2", "H2O"], tags=["两性"]),
    R(["Al(OH)3", "NaOH"], ["NaAlO2", "H2O"], tags=["两性"]),
    R(["SiO2", "NaOH"], ["Na2SiO3", "H2O"], tags=["酸性氧化物"]),
    R(["CO2", "Na2SiO3", "H2O"], ["H2SiO3", "Na2CO3"], tags=["复分解", "沉淀"]),
]

# --------------------------------------------------------------------------- #
# 十五、有机反应（加成 / 氧化 / 酯化 / 水解）
# --------------------------------------------------------------------------- #
_G += [
    R(["C2H4", "Br2"], ["C2H4Br2"], tags=["加成"]),
    R(["C2H4", "H2"], ["C2H6"], conditions="催化剂/加热", tags=["加成"]),
    R(["C2H4", "HCl"], ["C2H5Cl"], conditions="催化剂", tags=["加成"]),
    R(["C2H4", "H2O"], ["C2H5OH"], conditions="催化剂/加热加压", tags=["加成"]),
    R(["C2H2", "Br2"], ["C2H2Br2"], tags=["加成"]),
    R(["C2H2", "HCl"], ["C2H3Cl"], conditions="催化剂", tags=["加成"]),
    R(["C2H5OH", "O2"], ["CH3CHO", "H2O"], conditions="催化剂/加热", tags=["氧化"]),
    R(["CH3CHO", "O2"], ["CH3COOH"], conditions="催化剂/加热", tags=["氧化"]),
    R(["CH3CHO", "H2"], ["C2H5OH"], conditions="催化剂/加热", tags=["还原"]),
    R(["CH3COOH", "C2H5OH"], ["CH3COOC2H5", "H2O"],
      conditions="浓硫酸/加热", tags=["酯化"]),
    R(["CH3COOC2H5", "H2O"], ["CH3COOH", "C2H5OH"],
      conditions="稀硫酸/加热", tags=["水解"]),
    R(["C6H12O6"], ["C2H5OH", "CO2"], conditions="酒化酶",
      ion_mode="none", tags=["发酵"]),
    R(["C12H22O11", "H2O"], ["C6H12O6", "C6H12O6"],
      conditions="稀硫酸/加热", tags=["水解"]),
]

# --------------------------------------------------------------------------- #
# 十六、强氧化性酸与特殊氧化还原
# --------------------------------------------------------------------------- #
_G += [
    R(["Cu", "HNO3"], ["Cu(NO3)2", "NO2", "H2O"], conditions="浓硝酸", tags=["氧化还原"]),
    R(["Cu", "HNO3"], ["Cu(NO3)2", "NO", "H2O"], conditions="稀硝酸", tags=["氧化还原"]),
    R(["Fe", "HNO3"], ["Fe(NO3)3", "NO", "H2O"], conditions="稀硝酸", tags=["氧化还原"]),
    R(["C", "HNO3"], ["CO2", "NO2", "H2O"], conditions="浓硝酸/加热", tags=["氧化还原"]),
    R(["Cu", "H2SO4"], ["CuSO4", "SO2", "H2O"], conditions="浓硫酸/加热", tags=["氧化还原"]),
    R(["C", "H2SO4"], ["CO2", "SO2", "H2O"], conditions="浓硫酸/加热", tags=["氧化还原"]),
    R(["MnO2", "HCl"], ["MnCl2", "Cl2", "H2O"], conditions="浓盐酸/加热", tags=["氧化还原"]),
    R(["Fe", "FeCl3"], ["FeCl2"], tags=["归中"]),
    R(["Fe", "CuCl2"], ["FeCl2", "Cu"], tags=["置换"]),
    R(["Fe2O3", "CO"], ["Fe", "CO2"], conditions="高温", tags=["还原"]),
    R(["Fe3O4", "CO"], ["Fe", "CO2"], conditions="高温", tags=["还原"]),
    R(["SO2", "H2S"], ["S", "H2O"], tags=["归中"]),
    R(["H2S", "O2"], ["S", "H2O"], conditions="点燃/氧气不足", tags=["氧化"]),
    R(["H2S", "O2"], ["SO2", "H2O"], conditions="点燃/氧气充足", tags=["氧化"]),
    R(["Si", "NaOH", "H2O"], ["Na2SiO3", "H2"], tags=["特殊"]),
    R(["Al", "NaOH", "H2O"], ["NaAlO2", "H2"], tags=["特殊"]),
    R(["Cl2", "H2O"], ["HCl", "HClO"], tags=["卤素"]),
    R(["Fe2(SO4)3", "Cu"], ["FeSO4", "CuSO4"], tags=["氧化还原"]),
]

# --------------------------------------------------------------------------- #
# 十七、补充分解
# --------------------------------------------------------------------------- #
_G += [
    R(["CaSO4"], ["CaO", "SO3"], conditions="高温", ion_mode="none", tags=["分解"]),
    R(["MgSO4"], ["MgO", "SO3"], conditions="高温", ion_mode="none", tags=["分解"]),
    R(["NH4Cl"], ["NH3", "HCl"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["NH4NO3"], ["N2O", "H2O"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["(NH4)2CO3"], ["NH3", "H2O", "CO2"], conditions="加热",
      ion_mode="none", tags=["分解"]),
    R(["Cu2(OH)2CO3"], ["CuO", "H2O", "CO2"], conditions="加热",
      ion_mode="none", tags=["分解"]),
    R(["Na2CO3"], ["Na2O", "CO2"], conditions="高温", ion_mode="none", tags=["分解"]),
]

# --------------------------------------------------------------------------- #
# 十八、金属 + 稀酸（置换，补齐常用组合）
# --------------------------------------------------------------------------- #
for _m, _acid, _salt in [
    ("Mg", "HCl", "MgCl2"), ("Mg", "H2SO4", "MgSO4"),
    ("Al", "HCl", "AlCl3"),
    ("Zn", "HCl", "ZnCl2"),
    ("Fe", "HCl", "FeCl2"),
]:
    _G.append(R([_m, _acid], [_salt, "H2"], tags=["置换", "气体"]))

# --------------------------------------------------------------------------- #
# 十九、氧化物 + 水
# --------------------------------------------------------------------------- #
_G += [
    R(["CaO", "H2O"], ["Ca(OH)2"], tags=["化合"]),
    R(["Na2O", "H2O"], ["NaOH"], tags=["化合"]),
    R(["K2O", "H2O"], ["KOH"], tags=["化合"]),
    R(["BaO", "H2O"], ["Ba(OH)2"], tags=["化合"]),
    R(["SO3", "H2O"], ["H2SO4"], tags=["化合"]),
    R(["CO2", "H2O"], ["H2CO3"], tags=["化合"]),
    R(["SO2", "H2O"], ["H2SO3"], tags=["化合"]),
    R(["P2O5", "H2O"], ["H3PO4"], tags=["化合"]),
]

# --------------------------------------------------------------------------- #
# 二十、铵盐 + 碱（补卤化铵 / 硝酸铵）
# --------------------------------------------------------------------------- #
for _salt, _base, _by in [
    ("NH4Br", "NaOH", "NaBr"), ("NH4I", "NaOH", "NaI"),
    ("NH4Cl", "KOH", "KCl"), ("NH4NO3", "KOH", "KNO3"),
    ("NH4Cl", "Ba(OH)2", "BaCl2"),
]:
    _G.append(R([_salt, _base], [_by, "NH3", "H2O"], tags=["铵盐", "气体"]))

# --------------------------------------------------------------------------- #
# 二十一、酸式盐 + 碱 / 强酸制弱酸
# --------------------------------------------------------------------------- #
_G += [
    R(["NaHCO3", "NaOH"], ["Na2CO3", "H2O"], tags=["复分解"]),
    R(["Ca(HCO3)2", "Ca(OH)2"], ["CaCO3", "H2O"], tags=["复分解"]),
    R(["NaHSO4", "NaOH"], ["Na2SO4", "H2O"], tags=["复分解"]),
    R(["BaCl2", "H2SO4"], ["BaSO4", "HCl"], tags=["复分解", "沉淀"]),
    R(["Ba(NO3)2", "H2SO4"], ["BaSO4", "HNO3"], tags=["复分解", "沉淀"]),
]

# --------------------------------------------------------------------------- #
# 二十二、补充分解与单质化合
# --------------------------------------------------------------------------- #
_G += [
    R(["Mg(HCO3)2"], ["MgCO3", "H2O", "CO2"], conditions="加热",
      ion_mode="none", tags=["分解"]),
    R(["Na", "Cl2"], ["NaCl"], conditions="点燃", tags=["化合"]),
    R(["Mg", "N2"], ["Mg3N2"], conditions="点燃", tags=["化合"]),
    R(["Ca", "Cl2"], ["CaCl2"], conditions="点燃", tags=["化合"]),
]

EXTRA_REACTIONS = _G
