# -*- coding: utf-8 -*-
"""
教材经典反应库（批次 8：初高中无机主线 + 大学基础氧化还原 / 配合物）。

按教材章节覆盖：钠、镁、铝、铁、铜、氯、硫、氮、硅、卤素与银，
以及高一必修的工业流程与基础有机。约定同 reactions_extra.R。
"""
from reactions_extra import R

_G = []

# ------------------------------ 铝 ------------------------------ #
_G += [
    R(["Al(OH)3", "HCl"], ["AlCl3", "H2O"], tags=["两性"]),
    R(["AlCl3", "NaOH"], ["Al(OH)3", "NaCl"], tags=["复分解"]),
    R(["AlCl3", "NaOH"], ["NaAlO2", "NaCl", "H2O"], tags=["两性"]),
    R(["NaAlO2", "HCl", "H2O"], ["Al(OH)3", "NaCl"], tags=["两性"]),
    R(["Al2(SO4)3", "NH3·H2O"], ["Al(OH)3", "(NH4)2SO4"], tags=["复分解"]),
    R(["Al(OH)3", "H2SO4"], ["Al2(SO4)3", "H2O"], tags=["两性"]),
]

# ------------------------------ 铁 ------------------------------ #
_G += [
    R(["FeCl2", "Cl2"], ["FeCl3"], tags=["氧化"]),
    R(["Fe3O4", "HCl"], ["FeCl2", "FeCl3", "H2O"], tags=["复分解"]),
    R(["Fe(OH)2", "O2", "H2O"], ["Fe(OH)3"], tags=["氧化"]),
    R(["Fe2(SO4)3", "NaOH"], ["Fe(OH)3", "Na2SO4"], tags=["复分解", "沉淀"]),
    R(["Fe", "H2O"], ["Fe3O4", "H2"], conditions="高温水蒸气", tags=["氧化"]),
    R(["FeCl3", "KSCN"], ["Fe(SCN)3", "KCl"], tags=["检验"]),
    R(["FeCl3", "KI"], ["FeCl2", "I2", "KCl"], tags=["氧化还原"]),
    R(["FeCl3", "SO2", "H2O"], ["FeCl2", "H2SO4", "HCl"], tags=["氧化还原"]),
]

# ------------------------------ 铜 ------------------------------ #
_G += [
    R(["CuO", "H2"], ["Cu", "H2O"], conditions="加热", tags=["还原"]),
    R(["CuO", "CO"], ["Cu", "CO2"], conditions="加热", tags=["还原"]),
    R(["Cu(OH)2", "HCl"], ["CuCl2", "H2O"], tags=["复分解"]),
    R(["Cu2(OH)2CO3", "HCl"], ["CuCl2", "CO2", "H2O"], tags=["复分解"]),
    R(["CuSO4", "NH3·H2O"], ["Cu(NH3)4SO4", "H2O"], tags=["配合物"]),
]

# ------------------------------ 钠 ------------------------------ #
_G += [
    R(["Na", "O2"], ["Na2O2"], conditions="点燃", tags=["氧化"]),
    R(["Na", "O2"], ["Na2O"], tags=["氧化"]),
    R(["NaOH", "CO2"], ["NaHCO3"], tags=["复分解"]),
    R(["Na2CO3", "CO2", "H2O"], ["NaHCO3"], tags=["复分解"]),
    R(["Na2CO3", "Ca(OH)2"], ["CaCO3", "NaOH"], tags=["工业"]),
    R(["NaCl", "NH3", "CO2", "H2O"], ["NaHCO3", "NH4Cl"], tags=["侯氏制碱"]),
]

# ------------------------------ 镁 ------------------------------ #
_G += [
    R(["Mg", "CO2"], ["MgO", "C"], conditions="点燃", tags=["还原"]),
    R(["Mg3N2", "H2O"], ["Mg(OH)2", "NH3"], tags=["水解"]),
    R(["MgO", "H2O"], ["Mg(OH)2"], tags=["化合"]),
    R(["Mg(OH)2", "HCl"], ["MgCl2", "H2O"], tags=["复分解"]),
]

# ------------------------------ 氯 ------------------------------ #
_G += [
    R(["HClO"], ["HCl", "O2"], conditions="光照", tags=["分解"]),
    R(["Ca(ClO)2", "CO2", "H2O"], ["CaCO3", "HClO"], tags=["复分解"]),
    R(["NaClO", "CO2", "H2O"], ["NaHCO3", "HClO"], tags=["复分解"]),
    R(["Cl2", "KOH"], ["KCl", "KClO3", "H2O"], conditions="加热", tags=["歧化"]),
    R(["Cl2", "FeCl2"], ["FeCl3"], tags=["氧化"]),
    R(["Cl2", "SO2", "H2O"], ["H2SO4", "HCl"], tags=["氧化"]),
]

# ------------------------------ 硫 ------------------------------ #
_G += [
    R(["H2S", "NaOH"], ["Na2S", "H2O"], tags=["中和"]),
    R(["Na2SO3", "O2"], ["Na2SO4"], tags=["氧化"]),
    R(["Na2S", "FeCl3"], ["S", "FeCl2", "NaCl"], tags=["氧化还原"]),
    R(["Cu", "S"], ["Cu2S"], conditions="加热", tags=["化合"]),
    R(["Zn", "S"], ["ZnS"], conditions="加热", tags=["化合"]),
    R(["H2", "S"], ["H2S"], conditions="加热", tags=["化合"]),
]

# ------------------------------ 氮 ------------------------------ #
_G += [
    R(["NH3", "HCl"], ["NH4Cl"], tags=["化合"]),
    R(["NH3", "H2O"], ["NH3·H2O"], tags=["化合"]),
    R(["NH3", "CO2", "H2O"], ["NH4HCO3"], tags=["化合"]),
    R(["NH4HCO3", "NaCl"], ["NaHCO3", "NH4Cl"], tags=["复分解"]),
    R(["N2", "O2"], ["NO"], conditions="放电", tags=["化合"]),
    R(["NH4NO3"], ["N2O", "H2O"], conditions="加热", ion_mode="none", tags=["分解"]),
    R(["Cu", "HNO3"], ["Cu(NO3)2", "NO", "H2O"], conditions="稀硝酸", tags=["氧化还原"]),
]

# ------------------------------ 硅 ------------------------------ #
_G += [
    R(["Si", "O2"], ["SiO2"], conditions="高温", tags=["化合"]),
    R(["Si", "Cl2"], ["SiCl4"], conditions="高温", tags=["化合"]),
    R(["Na2SiO3", "CO2", "H2O"], ["H2SiO3", "Na2CO3"], tags=["复分解"]),
]

# ------------------------------ 卤素 / 银 ------------------------------ #
_G += [
    R(["AgNO3", "HCl"], ["AgCl", "HNO3"], tags=["复分解", "沉淀"]),
    R(["AgNO3", "HBr"], ["AgBr", "HNO3"], tags=["复分解", "沉淀"]),
    R(["AgCl", "NH3·H2O"], ["Ag(NH3)2Cl", "H2O"], tags=["配合物"]),
    R(["AgNO3", "NaOH"], ["Ag2O", "NaNO3", "H2O"], tags=["复分解"]),
]

# ------------------------------ 工业 / 氧化还原 ------------------------------ #
_G += [
    R(["C", "H2O"], ["CO", "H2"], conditions="高温", tags=["水煤气"]),
    R(["CO", "H2O"], ["CO2", "H2"], conditions="催化剂/加热", tags=["变换"]),
    R(["CaC2", "H2O"], ["Ca(OH)2", "C2H2"], tags=["水解"]),
    R(["K2Cr2O7", "HCl"], ["KCl", "CrCl3", "Cl2", "H2O"],
      conditions="浓盐酸/加热", tags=["氧化还原"]),
    R(["KMnO4", "HCl"], ["KCl", "MnCl2", "Cl2", "H2O"],
      conditions="浓盐酸/加热", tags=["氧化还原"]),
    R(["SO2", "KMnO4", "H2O"], ["K2SO4", "MnSO4", "H2SO4"], tags=["氧化还原"]),
    R(["H2O2", "KMnO4", "H2SO4"], ["O2", "MnSO4", "K2SO4", "H2O"],
      coeffs=[5, 2, 3, 5, 2, 1, 8], tags=["氧化还原"]),
]

# ------------------------------ 基础有机 ------------------------------ #
_G += [
    R(["CH4"], ["C2H2", "H2"], conditions="高温", ion_mode="none", tags=["裂解"]),
    R(["C2H5OH"], ["C2H4", "H2O"], conditions="浓硫酸/170℃", ion_mode="none", tags=["消去"]),
    R(["C2H5OH"], ["C2H5OC2H5", "H2O"], conditions="浓硫酸/140℃",
      ion_mode="none", tags=["取代"]),
    R(["CH3COOH", "NaHCO3"], ["CH3COONa", "H2O", "CO2"], tags=["复分解", "气体"]),
    R(["CH3COOH", "Na2CO3"], ["CH3COONa", "H2O", "CO2"], tags=["复分解", "气体"]),
    R(["C2H5OH", "Na"], ["C2H5ONa", "H2"], tags=["取代"]),
    R(["C6H6", "H2"], ["C6H12"], conditions="催化剂/加热", tags=["加成"]),
    R(["C6H6", "Br2"], ["C6H5Br", "HBr"], conditions="催化剂", tags=["取代"]),
]

EXTRA_REACTIONS = _G
