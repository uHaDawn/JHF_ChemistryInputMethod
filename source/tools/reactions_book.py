# -*- coding: utf-8 -*-
"""《高中化学方程式手册》新增反应（自动生成，勿手改）。

来源：delivery/chem_book_extract/extracted_raw.json 中 status=ok 且
reaction_dict.json 原本没有的条目；系数由 gen_reaction_dict.py 重新配平校验。
化学式 ASCII 约定同 gen_reaction_dict.py：下标写数字、电荷用 ^、水合物用 ·。
"""

EXTRA_REACTIONS = [
    {"reactants": ["Ag2CO3", "H^+"], "products": ["Ag^+", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页2 Ag2CO3
    {"reactants": ["Ag2CO3", "HNO3"], "products": ["AgNO3", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页2 Ag2CO3
    {"reactants": ["Ag^+", "Fe"], "products": ["Ag", "Fe^2+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页2 金属活动顺序表
    {"reactants": ["Ag^+", "H2S"], "products": ["Ag2S", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页2 金属活动顺序表
    {"reactants": ["Ag^+", "I^-"], "products": ["AgI"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页2 金属活动顺序表
    {"reactants": ["Ag^+", "NH3·H2O"], "products": ["Ag(NH3)2^+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页2 金属活动顺序表
    {"reactants": ["Ag^+", "NH3·H2O"], "products": ["AgOH", "NH4^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["AgOH", "NH3·H2O"], "products": ["[Ag(NH3)2]^+", "OH^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["AgNO3", "NH3·H2O"], "products": ["AgOH", "NH4NO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["AgOH", "NH3·H2O"], "products": ["Ag(NH3)2OH", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["AgNO3", "NH3·H2O"], "products": ["NH4NO3", "Ag(NH3)2OH", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["Ag2O", "NH3"], "products": ["H2O", "Ag3N"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["Ag3N"], "products": ["Ag", "N2"],
     "conditions": "",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["Ag^+", "OH^-"], "products": ["AgOH"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["AgOH"], "products": ["Ag2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, True, False]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["Ag^+", "PO4^3-"], "products": ["Ag3PO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["Ag^+", "S^2-"], "products": ["Ag2S"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["Ag^+", "SO3^2-"], "products": ["Ag2SO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["Ag^+", "SO4^2-"], "products": ["Ag2SO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页2 银氨溶液的配制和反应原理
    {"reactants": ["Ag(NH3)2OH", "CH3CHO"], "products": ["CH3COONH4", "NH3", "H2O", "Ag"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, True]},   # 书页4 Ag(NH3)2OH
    {"reactants": ["Ag(NH3)2OH", "CH3CH2CHO"], "products": ["Ag", "NH3", "H2O", "CH3CH2COONH4"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False], "precip": [False, False, True, False, False, False]},   # 书页4 Ag(NH3)2OH
    {"reactants": ["Ag(NH3)2OH", "CHO-CHO"], "products": ["NH4OOC-COONH4", "Ag", "NH3", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, True, False, False]},   # 书页4 Ag(NH3)2OH
    {"reactants": ["Ag(NH3)2OH", "CH2OH(CHOH)4CHO"], "products": ["Ag", "NH3", "H2O", "CH2OH(CHOH)4COONH4"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False], "precip": [False, False, True, False, False, False]},   # 书页4 Ag(NH3)2OH
    {"reactants": ["Ag(NH3)2OH", "CH3OH(CHOH)4CHO"], "products": ["Ag", "CH3OH(CHOH)4COOH", "NH3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, True, False, False, False]},   # 书页4 Ag(NH3)2OH
    {"reactants": ["[Ag(NH3)2]^+", "HCHO", "OH^-"], "products": ["CO3^2-", "NH4^+", "Ag", "NH3", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False, False, False], "precip": [False, False, False, False, False, True, False, False]},   # 书页4 [Ag(NH3)2]+
    {"reactants": ["Ag(NH3)2OH", "HCHO"], "products": ["HCOONH4", "Ag", "NH3", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, True, False, False]},   # 书页4 甲醛和银氨溶液发生银镜反应
    {"reactants": ["[Ag(NH3)2]^+", "HCHO", "OH^-"], "products": ["HCOO^-", "NH4^+", "Ag", "NH3", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False, False, False], "precip": [False, False, False, False, False, True, False, False]},   # 书页4 甲醛和银氨溶液发生银镜反应
    {"reactants": ["[Ag(NH3)2]^+", "CH3CHO", "OH^-"], "products": ["CH3COO^-", "NH4^+", "Ag", "NH3", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False, False, False], "precip": [False, False, False, False, False, True, False, False]},   # 书页4 甲醛和银氨溶液发生银镜反应
    {"reactants": ["Ag(NH3)2OH", "HCOONH4"], "products": ["(NH4)2CO3", "Ag", "NH3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, True, False, False]},   # 书页6 
    {"reactants": ["Ag(NH3)2OH", "HCOONa"], "products": ["NaHCO3", "Ag", "NH3", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, True, False, False]},   # 书页6 
    {"reactants": ["Ag(NH3)2OH", "HCOOC2H5"], "products": ["C2H5OCOONH4", "Ag", "NH3", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, True, False, False]},   # 书页6 
    {"reactants": ["Ag^+", "Br^-"], "products": ["AgBr"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页6 Ag+
    {"reactants": ["Ag^+", "CO3^2-"], "products": ["Ag2CO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页6 Ag+
    {"reactants": ["AgNO3", "AlCl3"], "products": ["AgCl", "Al(NO3)3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["AgNO3", "BaCl2"], "products": ["AgCl", "Ba(NO3)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["AgNO3", "Cl2", "H2O"], "products": ["AgCl", "HNO3", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, True, False, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["AgNO3", "Cu"], "products": ["Ag", "Cu(NO3)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["AgNO3", "Fe"], "products": ["Ag", "Fe(NO3)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["AgNO3", "H2O"], "products": ["AgOH", "HNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["Ag^+", "H2O"], "products": ["AgOH", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["AgNO3", "H3PO3"], "products": ["Ag", "NO", "H3PO4"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, True, False, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["AgNO3", "H2S"], "products": ["Ag2S", "HNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["Cu(NO3)2", "H2S"], "products": ["CuS", "HNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页6 硝酸盐加热分解
    {"reactants": ["Ag", "H2SO4"], "products": ["Ag2SO4", "SO2", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页6 金属和硝酸的反应
    {"reactants": ["Ag", "NO3^-", "H^+"], "products": ["Ag^+", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页6 金属和硝酸的反应
    {"reactants": ["AgNO3", "NaOH"], "products": ["AgOH", "NaNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页8 
    {"reactants": ["AgNO3", "NaX"], "products": ["AgX", "NaNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页8 
    {"reactants": ["AgNO3", "Zn"], "products": ["Ag", "Zn(NO3)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页8 
    {"reactants": ["Ag2O"], "products": ["Ag", "O2"],
     "conditions": "加热",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页8 Ag2O
    {"reactants": ["AgOH", "NH3"], "products": ["[Ag(NH3)2]^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页8 AgOH
    {"reactants": ["Ag2O", "Zn", "H2O"], "products": ["Ag", "Zn(OH)2"],
     "conditions": "放电",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页8 金属冶炼常用原理
    {"reactants": ["Zn", "OH^-"], "products": ["e^-", "Zn(OH)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页8 金属冶炼常用原理
    {"reactants": ["Al", "H2SO4"], "products": ["Al2(SO4)3", "SO2", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页10 元素金属性强弱的判断标准
    {"reactants": ["Al", "Hg(NO3)2"], "products": ["Al(NO3)3", "Hg"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页10 元素金属性强弱的判断标准
    {"reactants": ["Al", "Co3O4"], "products": ["Al2O3", "Co"],
     "conditions": "高温",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页10 卤素单质和金属反应
    {"reactants": ["Al", "Cu^2+"], "products": ["Al^3+", "Cu"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页10 卤素单质和金属反应
    {"reactants": ["Al", "Cu(NO3)2"], "products": ["Cu", "Al(NO3)3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页10 卤素单质和金属反应
    {"reactants": ["Al", "OH^-", "H2O"], "products": ["AlO2^-", "H2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页10 铝酸钠
    {"reactants": ["Al", "OH^-", "H2O"], "products": ["[Al(OH)4]^-", "H2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页12 
    {"reactants": ["Al2(CO3)3", "H2O"], "products": ["Al(OH)3", "CO2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, True, False]},   # 书页12 Al2(CO3)3
    {"reactants": ["Al^3+", "AlO2^-", "H2O"], "products": ["Al(OH)3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, True]},   # 书页12 Al3+
    {"reactants": ["Al(OH)3", "OH^-"], "products": ["AlO2^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页12 Al3+和 OH-反应
    {"reactants": ["Al^3+", "OH^-", "SO4^2-", "Ba^2+"], "products": ["AlO2^-", "H2O", "BaSO4"],
     "conditions": "",
     "gas": [False, False, False, False, False, False, False], "precip": [False, False, False, False, False, False, True]},   # 书页12 Al3+和 OH-反应
    {"reactants": ["Al^3+", "S^2-", "H2O"], "products": ["Al(OH)3", "H2S"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, True, False]},   # 书页12 Al3+和 OH-反应
    {"reactants": ["Al^3+", "SO3^2-", "H2O"], "products": ["Al(OH)3", "SO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, True, False]},   # 书页12 Al3+和 OH-反应
    {"reactants": ["Al^3+", "CO3^2-", "H2O"], "products": ["Al(OH)3", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, True, False]},   # 书页12 双水解反应方程式的快速书写
    {"reactants": ["Al^3+", "HCO3^-"], "products": ["Al(OH)3", "CO2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, True, False]},   # 书页12 双水解反应方程式的快速书写
    {"reactants": ["Al^3+", "NH3·H2O"], "products": ["Al(OH)3", "NH4^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页12 实验室制备氢氧化铝
    {"reactants": ["Al^3+", "OH^-"], "products": ["Al(OH)3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页12 实验室制备氢氧化铝
    {"reactants": ["Al^3+", "OH^-"], "products": ["AlO2^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页12 实验室制备氢氧化铝
    {"reactants": ["Al^3+", "O^2-"], "products": ["Al", "O2"],
     "conditions": "电解",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页12 实验室制备氢氧化铝
    {"reactants": ["Al(NO3)3", "H2O"], "products": ["Al(OH)3", "HNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页14 Al(NO3)3
    {"reactants": ["O^2-"], "products": ["e^-", "O2"],
     "conditions": "",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页14 Al2O3
    {"reactants": ["Al2O3"], "products": ["Al^3+", "O^2-"],
     "conditions": "熔融",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页14 Al2O3
    {"reactants": ["Al2O3", "H^+"], "products": ["Al^3+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页14 Al2O3
    {"reactants": ["Al2O3", "OH^-"], "products": ["AlO2^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页14 Al2O3
    {"reactants": ["AlCl3"], "products": ["Al^3+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页14 AlCl3
    {"reactants": ["Al^3+", "H2O"], "products": ["Al(OH)3", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页14 AlCl3
    {"reactants": ["AlCl3", "Na2CO3", "H2O"], "products": ["Al(OH)3", "NaCl", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, False, True], "precip": [False, False, False, True, False, False]},   # 书页14 AlCl3
    {"reactants": ["AlCl3", "NaOH"], "products": ["NaCl", "NaAlO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页14 AlCl3溶液中加过量的氢氧化钠溶液
    {"reactants": ["Al(OH)3", "HNO3"], "products": ["Al(NO3)3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页16 Al(OH)3
    {"reactants": ["Al(OH)3", "OH^-"], "products": ["[Al(OH)4]^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页16 Al(OH)3
    {"reactants": ["AlO2^-", "CO2", "H2O"], "products": ["Al(OH)3", "CO3^2-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页16 AlO2-
    {"reactants": ["AlO2^-", "CO2", "H2O"], "products": ["Al(OH)3", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页16 AlO2-
    {"reactants": ["AlO2^-", "Fe^3+", "H2O"], "products": ["Al(OH)3", "Fe(OH)3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, True]},   # 书页16 AlO2-
    {"reactants": ["AlO2^-", "H^+"], "products": ["Al^3+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页16 AlO2-
    {"reactants": ["AlO2^-", "H^+", "H2O"], "products": ["Al(OH)3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, True]},   # 书页16 AlO2-
    {"reactants": ["Al(OH)3", "H^+"], "products": ["Al^3+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页16 AlO2-
    {"reactants": ["AlO2^-", "HCO3^-", "H2O"], "products": ["Al(OH)3", "CO3^2-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页16 AlO2-
    {"reactants": ["AlO2^-", "H2O"], "products": ["Al(OH)3", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页16 AlO2-
    {"reactants": ["Al(OH)3"], "products": ["AlO2^-", "H2O", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页16 AlO2-
    {"reactants": ["Al(OH)3"], "products": ["Al^3+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页16 AlO2-
    {"reactants": ["Al2(SO4)3"], "products": ["Al^3+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页18 Al2(SO4)3
    {"reactants": ["Al2(SO4)3", "Ca(HCO3)2"], "products": ["CaSO4", "Al(OH)3", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, True, True, False]},   # 书页18 Al2(SO4)3
    {"reactants": ["Al2(SO4)3", "H2O"], "products": ["Al(OH)3", "H2SO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页18 Al2(SO4)3
    {"reactants": ["Al^3+", "H2O"], "products": ["H^+", "Al(OH)3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, True]},   # 书页18 Al2(SO4)3
    {"reactants": ["Al2(SO4)3", "NaAlO2", "H2O"], "products": ["Al(OH)3", "Na2SO4"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页18 Al2(SO4)3
    {"reactants": ["Al2(SO4)3", "Na2CO3", "H2O"], "products": ["Al(OH)3", "Na2SO4", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, False, True], "precip": [False, False, False, True, False, False]},   # 书页18 Al2(SO4)3
    {"reactants": ["Ba^2+", "CO3^2-"], "products": ["BaCO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "HCO3^-", "OH^-"], "products": ["BaCO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "HCO3^-", "OH^-"], "products": ["CO3^2-", "BaCO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, False]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "OH^-", "CO2"], "products": ["BaCO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页18 Ba^2+
    {"reactants": ["BaCO3", "CO2", "H2O"], "products": ["Ba^2+", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页18 Ba^2+
    {"reactants": ["OH^-", "CO2"], "products": ["HCO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "OH^-", "Cu^2+", "SO4^2-"], "products": ["BaSO4", "Cu(OH)2"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, True]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "OH^-", "Fe^3+", "SO4^2-"], "products": ["BaSO4", "Fe(OH)3"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, True]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "OH^-", "H^+", "SO4^2-"], "products": ["BaSO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, False]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "OH^-", "Mg^2+", "SO4^2-"], "products": ["BaSO4", "Mg(OH)2"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, True]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "OH^-", "NH4^+", "H^+", "SO4^2-"], "products": ["BaSO4", "NH3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False, True, False], "precip": [False, False, False, False, False, True, False, False]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "OH^-", "NH4^+", "H^+", "SO4^2-"], "products": ["BaSO4", "NH3·H2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False, False, False], "precip": [False, False, False, False, False, True, False, False]},   # 书页18 Ba^2+
    {"reactants": ["Ba^2+", "OH^-", "NH4^+", "HCO3^-"], "products": ["BaCO3", "NH3·H2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False, False], "precip": [False, False, False, False, True, False, False]},   # 书页20 
    {"reactants": ["Ba^2+", "OH^-", "SO2"], "products": ["BaSO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页20 
    {"reactants": ["BaSO3", "SO2", "H2O"], "products": ["Ba^2+", "HSO3^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页20 
    {"reactants": ["OH^-", "SO2"], "products": ["HSO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页20 
    {"reactants": ["Ba^2+", "SO3^2-"], "products": ["BaSO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页20 
    {"reactants": ["BaCO3", "H^+"], "products": ["Ba^2+", "H2O", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页20 BaCO3
    {"reactants": ["BaCO3", "Na2SO4"], "products": ["BaSO4", "Na2CO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页20 BaCO3
    {"reactants": ["BaCl2"], "products": ["Ba^2+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页20 BaCl2
    {"reactants": ["BaCl2", "CuSO4"], "products": ["CuCl2", "BaSO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, True]},   # 书页20 BaCl2
    {"reactants": ["Ba(NO3)2", "K2CO3"], "products": ["BaCO3", "KNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页22 Ba(NO3)2
    {"reactants": ["Ba(OH)2"], "products": ["Ba^2+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页22 Ba(OH)2
    {"reactants": ["Ba(OH)2", "CO2"], "products": ["Ba(HCO3)2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页22 Ba(OH)2
    {"reactants": ["Ba(OH)2", "FeSO4"], "products": ["Fe(OH)2", "BaSO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, True]},   # 书页22 Ba(OH)2
    {"reactants": ["Ba(OH)2", "KAl(SO4)2"], "products": ["Al(OH)3", "BaSO4", "K2SO4"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, True, True, False]},   # 书页22 Ba(OH)2
    {"reactants": ["Ba(OH)2", "KAl(SO4)2"], "products": ["BaSO4", "KAlO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, True, False, False]},   # 书页22 Ba(OH)2
    {"reactants": ["Ba(OH)2", "(NH4)2SO4"], "products": ["BaSO4", "NH3·H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页22 Ba(OH)2
    {"reactants": ["Ba(OH)2", "NaHSO4"], "products": ["BaSO4", "NaOH", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, True, False, False]},   # 书页22 Ba(OH)2
    {"reactants": ["Ba(OH)2", "NaHSO4"], "products": ["BaSO4", "Na2SO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, True, False, False]},   # 书页22 Ba(OH)2
    {"reactants": ["BaSO3", "SO2", "H2O"], "products": ["Ba(HSO3)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页22 Ba(OH)2
    {"reactants": ["Ba(OH)2", "SO2"], "products": ["Ba(HSO3)2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页22 Ba(OH)2
    {"reactants": ["BaSO3", "H^+"], "products": ["Ba^2+", "SO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页24 
    {"reactants": ["BaSO3", "HNO3"], "products": ["BaSO4", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页24 
    {"reactants": ["BaSO3", "O2"], "products": ["BaSO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页24 
    {"reactants": ["Br2", "CH2=CHCH=CH2"], "products": ["CH2BrCHBrCH=CH2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页24 1,3-丁二烯和溴发生1,2-加成
    {"reactants": ["Br2", "CH2=CH-CH=CH2"], "products": ["CH2Br-CH=CH-CH2Br"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页24 1,3-丁二烯和溴发生1,4-加成
    {"reactants": ["Br2", "CH2=CH2"], "products": ["CH2Br-CH2Br"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页24 2Al+3Cl2
    {"reactants": ["BaSO4"], "products": ["Ba^2+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页24 BaSO4
    {"reactants": ["Br2", "CH2=CHCH3"], "products": ["CH2Br-CHBr-CH3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页24 卤素单质和烯烃反应
    {"reactants": ["Br2", "BrHC=CHBr"], "products": ["Br2HC-CHBr2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页24 溴和乙炔加成
    {"reactants": ["Br2", "Fe^2+"], "products": ["Fe^3+", "Br^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页26 
    {"reactants": ["Br2", "FeCl2"], "products": ["FeCl3", "FeBr3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页26 
    {"reactants": ["Br2", "FeI2"], "products": ["FeBr3", "I2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页26 
    {"reactants": ["Br2", "I^-"], "products": ["Br^-", "I2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页26 
    {"reactants": ["Br2", "H2O"], "products": ["HBr", "HBrO"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页26 卤素单质和氢气反应
    {"reactants": ["X2", "H2O"], "products": ["HX", "HXO"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页26 卤素单质和氢气反应
    {"reactants": ["Br2", "H2O", "H2SO3"], "products": ["H2SO4", "HBr"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页26 卤素单质和氢气反应
    {"reactants": ["Br2", "H2S", "H2O"], "products": ["H2SO4", "HBr"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页26 卤素单质和氢气反应
    {"reactants": ["Br2", "H2S"], "products": ["S", "H^+", "Br^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, True, False, False]},   # 书页26 卤素单质和氢气反应
    {"reactants": ["Br2", "H2S"], "products": ["S", "HBr"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页26 卤素单质和氢气反应
    {"reactants": ["Br2", "Na"], "products": ["NaBr"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页26 卤素单质和氢气反应
    {"reactants": ["Br2", "I^-", "H2O"], "products": ["IO3^-", "Br^-", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页28 
    {"reactants": ["Br2", "SO2", "H2O"], "products": ["HBr", "H2SO4"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页28 
    {"reactants": ["Br2", "SO3^2-", "H2O"], "products": ["H^+", "SO4^2-", "Br^-"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页28 
    {"reactants": ["Br^-", "Cl2"], "products": ["Br2", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页28 Br^-
    {"reactants": ["Br^-", "Fe^2+", "Cl2"], "products": ["Fe^3+", "Cl^-", "Br2"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页28 元素非金属性强弱的判断标准
    {"reactants": ["Cl2", "Fe^2+"], "products": ["Fe^3+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页28 元素非金属性强弱的判断标准
    {"reactants": ["CN^-", "H2O"], "products": ["HCN", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页30 CN^-
    {"reactants": ["CN^-", "OH^-", "Cl2"], "products": ["CO2", "N2", "Cl^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False, False], "precip": [False, False, False, False, False, False, False]},   # 书页30 CN^-
    {"reactants": ["KOH", "KCN", "Cl2"], "products": ["KOCN", "KCl", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页30 CN^-
    {"reactants": ["CO", "Hb"], "products": ["HbCO"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页32 
    {"reactants": ["CO2", "Ca^2+", "ClO^-", "H2O"], "products": ["CaCO3", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, False]},   # 书页32 CO2
    {"reactants": ["CO2", "Ca^2+", "OH^-"], "products": ["CaCO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页32 CO2
    {"reactants": ["CO2", "CaCO3", "H2O"], "products": ["Ca^2+", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页32 CO2
    {"reactants": ["CO2", "Ca(ClO)2", "H2O"], "products": ["Ca(HCO3)2", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页32 CO2
    {"reactants": ["CO2", "ClO^-", "H2O"], "products": ["CO3^2-", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页34 
    {"reactants": ["CO2", "ClO^-", "H2O"], "products": ["HCO3^-", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页34 
    {"reactants": ["CO2", "H2O", "Na2SiO3"], "products": ["NaHCO3", "H2SiO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, True]},   # 书页34 
    {"reactants": ["CO2", "NaClO", "H2O"], "products": ["Na2CO3", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页36 CO2+2H2O+NaAlO2
    {"reactants": ["Na2O2", "CO"], "products": ["Na2CO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页36 CO2+2H2O+NaAlO2
    {"reactants": ["CO2", "NH3·H2O"], "products": ["NH4^+", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页36 联合制碱法
    {"reactants": ["CO2", "NH3·H2O"], "products": ["NH4HCO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页36 联合制碱法
    {"reactants": ["CO2", "O2", "Cu", "H2O"], "products": ["Cu(OH)2·CuCO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页38 
    {"reactants": ["CO2", "SiO3^2-", "H2O"], "products": ["H2SiO3", "CO3^2-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页38 
    {"reactants": ["H2O", "SiO3^2-", "CO2"], "products": ["H4SiO4", "CO3^2-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页38 
    {"reactants": ["CO2", "SiO3^2-", "H2O"], "products": ["H2SiO3", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页38 
    {"reactants": ["SiO3^2-", "CO2", "H2O"], "products": ["H4SiO4", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页38 
    {"reactants": ["CO3^2-", "Ca(OH)2"], "products": ["CaCO3", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页38 CO3^2-
    {"reactants": ["CO3^2-", "CaSO4"], "products": ["CaCO3", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页38 CO3^2-
    {"reactants": ["CO3^2-", "Cu^2+"], "products": ["CuCO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页38 CO3^2-
    {"reactants": ["Cu^2+", "CO3^2-", "H2O"], "products": ["CO2", "Cu2(OH)2CO3"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, True]},   # 书页38 CO3^2-
    {"reactants": ["CH3COOH", "CO3^2-"], "products": ["CH3COO^-", "H2O", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页38 CO3^2-
    {"reactants": ["CO3^2-", "Fe^3+", "H2O"], "products": ["Fe(OH)3", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, True, False]},   # 书页38 CO3^2-
    {"reactants": ["CO3^2-", "H^+"], "products": ["HCO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页38 CO3^2-
    {"reactants": ["HCO3^-", "H^+"], "products": ["H2CO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页38 CO3^2-
    {"reactants": ["CO3^2-", "H2O"], "products": ["HCO3^-", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页38 CO3^2-
    {"reactants": ["HCO3^-", "H2O"], "products": ["H2CO3", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页38 CO3^2-
    {"reactants": ["CO3^2-", "Mg^2+", "Ca(OH)2"], "products": ["Mg(OH)2", "CaCO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页38 CO3^2-
    {"reactants": ["CO3^2-", "SO2", "H2O"], "products": ["HCO3^-", "SO3^2-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页40 
    {"reactants": ["CO3^2-", "SO2", "H2O"], "products": ["HSO3^-", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页40 
    {"reactants": ["Ca", "H2"], "products": ["CaH2"],
     "conditions": "加热",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页40 Ca
    {"reactants": ["Ca^2+", "C17H35COO^-"], "products": ["Ca(C17H35COO)2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页40 Ca2+
    {"reactants": ["Ca^2+", "C2O4^2-"], "products": ["CaC2O4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页40 Ca2+
    {"reactants": ["Ca^2+", "HCO3^-"], "products": ["CaCO3", "H2O", "CO2"],
     "conditions": "加热",
     "gas": [False, False, False, False, True], "precip": [False, False, True, False, False]},   # 书页40 Ca2+
    {"reactants": ["Ca^2+", "HCO3^-", "OH^-"], "products": ["CaCO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页40 Ca2+
    {"reactants": ["Ca^2+", "HCO3^-", "OH^-"], "products": ["CaCO3", "H2O", "CO3^2-"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, True, False, False]},   # 书页40 Ca2+
    {"reactants": ["Ca^2+", "OH^-"], "products": ["Ca(OH)2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页40 Ca2+
    {"reactants": ["Ca^2+", "SO2", "OH^-"], "products": ["CaSO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页40 Ca2+
    {"reactants": ["Ca^2+", "SO4^2-"], "products": ["CaSO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页40 Ca2+
    {"reactants": ["CaC2", "H2O"], "products": ["C2H2", "Ca(OH)2"],
     "conditions": "",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页40 CaC2
    {"reactants": ["CaCO3"], "products": ["Ca^2+", "CO3^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页42 CaCO3
    {"reactants": ["CaCl2", "K2SO4"], "products": ["CaSO4", "KCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页42 CaCl2
    {"reactants": ["CaCl2", "NaOH"], "products": ["Ca(OH)2", "NaCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页42 CaCl2
    {"reactants": ["CaCO3", "H^+"], "products": ["Ca^2+", "H2O", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页42 绝大多数盐是强电解质
    {"reactants": ["CaCO3", "HCl"], "products": ["CaCl2", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页42 绝大多数盐是强电解质
    {"reactants": ["CaCO3", "HNO3"], "products": ["Ca(NO3)2", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页42 绝大多数盐是强电解质
    {"reactants": ["CaCO3", "Na2S"], "products": ["Na2CO3", "CaS"],
     "conditions": "1000℃",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页42 绝大多数盐是强电解质
    {"reactants": ["C", "Na2SO4"], "products": ["Na2S", "CO2"],
     "conditions": "1000℃",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页42 绝大多数盐是强电解质
    {"reactants": ["NaCl", "NaHSO4"], "products": ["Na2SO4", "HCl"],
     "conditions": "600~700℃",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页42 绝大多数盐是强电解质
    {"reactants": ["Ca(ClO)2"], "products": ["Ca^2+", "ClO^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页44 Ca(ClO)2
    {"reactants": ["Ca(ClO)2", "HCl"], "products": ["CaCl2", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页44 Ca(ClO)2
    {"reactants": ["Ca(ClO)2", "H2O"], "products": ["Ca(OH)2", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页44 Ca(ClO)2
    {"reactants": ["Ca(ClO)2", "SO2", "H2O"], "products": ["CaSO4", "HCl", "H2SO4"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页44 Ca(ClO)2
    {"reactants": ["Ca(HCO3)2"], "products": ["Ca^2+", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页44 Ca(HCO3)2
    {"reactants": ["Ca(H2PO4)2", "HCl"], "products": ["CaCl2", "H3PO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页46 
    {"reactants": ["Ca(OH)2"], "products": ["Ca^2+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页46 Ca(OH)2
    {"reactants": ["Ca(OH)2", "Cl2"], "products": ["Ca^2+", "Cl^-", "ClO^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页46 Ca(OH)2
    {"reactants": ["Ca(OH)2", "Cl2"], "products": ["CaCl2", "Ca(ClO3)2", "H2O"],
     "conditions": "70℃",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页46 Ca(OH)2
    {"reactants": ["Ca(OH)2", "H^+"], "products": ["Ca^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页46 Ca(OH)2
    {"reactants": ["Ca(OH)2", "HCl"], "products": ["H2O", "CaCl2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页46 Ca(OH)2
    {"reactants": ["CaO", "FeS"], "products": ["CaS", "FeO"],
     "conditions": "高温",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页46 CaO
    {"reactants": ["CaO", "H^+"], "products": ["Ca^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页46 CaO
    {"reactants": ["CaO", "NH3·H2O"], "products": ["Ca(OH)2", "NH3"],
     "conditions": "加热",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页46 CaO
    {"reactants": ["NH3·H2O"], "products": ["NH4^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页46 CaO
    {"reactants": ["CaO", "SO3"], "products": ["CaSO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页46 CaO
    {"reactants": ["Ca(OH)2", "SO2"], "products": ["Ca(HSO3)2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页48 
    {"reactants": ["CaSO3", "SO2", "H2O"], "products": ["Ca(HSO3)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页48 
    {"reactants": ["Ca(OH)2", "SO2"], "products": ["Ca^2+", "HSO3^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页48 
    {"reactants": ["Ca3(PO4)2", "H3PO4"], "products": ["Ca(H2PO4)2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页48 Ca3(PO4)2
    {"reactants": ["Ca3(PO4)2", "H2SO4"], "products": ["CaSO4", "Ca(H2PO4)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页48 Ca3(PO4)2
    {"reactants": ["P4", "O2"], "products": ["P2O5"],
     "conditions": "点燃",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页48 Ca3(PO4)2
    {"reactants": ["CaSO3", "H^+"], "products": ["Ca^2+", "SO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页48 CaSO3
    {"reactants": ["CaSO3", "H2SO4"], "products": ["CaSO4", "SO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页48 CaSO3
    {"reactants": ["CaSO3", "O2"], "products": ["CaSO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页48 CaSO3
    {"reactants": ["CaSO3", "SO2", "H2O"], "products": ["Ca^2+", "HSO3^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页48 CaSO3
    {"reactants": ["CaSO4"], "products": ["Ca^2+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页50 CaSO4
    {"reactants": ["CaSO4·2H2O"], "products": ["CaSO4·H2O"],
     "conditions": "150~170℃,加热",
     "gas": [False, False], "precip": [False, False]},   # 书页50 CaSO4·2H2O
    {"reactants": ["Cl2", "CH2=CH2"], "products": ["CH2Cl-CH2Cl"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页50 Cl2
    {"reactants": ["CH2=CH-CH=CH2", "Cl2"], "products": ["CH2Cl-CH=CH-CH2Cl"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页50 Cl2
    {"reactants": ["Cl2", "C6H5-CH3"], "products": ["C6H5-CH2Cl", "HCl"],
     "conditions": "光照",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页50 Cl2
    {"reactants": ["Cl2", "Fe^2+", "I^-"], "products": ["Fe^3+", "I2", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页52 卤素离子和亚铁离子还原性的比较
    {"reactants": ["I^-", "Cl2"], "products": ["I2", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页52 卤素离子和亚铁离子还原性的比较
    {"reactants": ["Cl2", "FeI2"], "products": ["FeCl2", "I2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页52 卤素离子和亚铁离子还原性的比较
    {"reactants": ["Cl2", "FeI2"], "products": ["FeCl3", "I2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页52 卤素离子和亚铁离子还原性的比较
    {"reactants": ["Cl2", "HI"], "products": ["HCl", "I2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页52 卤素离子和亚铁离子还原性的比较
    {"reactants": ["Cl2", "H2O"], "products": ["H^+", "Cl^-", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页52 卤素离子和亚铁离子还原性的比较
    {"reactants": ["Cl2", "H2O", "H2SO3"], "products": ["H^+", "SO4^2-", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页54 
    {"reactants": ["Cl2", "H2O", "H2SO3"], "products": ["H2SO4", "HCl"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页54 
    {"reactants": ["Cl2", "H2S"], "products": ["S", "HCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页54 
    {"reactants": ["Cl2", "NaOH"], "products": ["NaClO", "NaCl", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页54 氧化还原反应
    {"reactants": ["Cl2", "NaOH"], "products": ["NaClO3", "NaCl", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页54 氧化还原反应
    {"reactants": ["Cl2", "OH^-"], "products": ["ClO^-", "Cl^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页54 氧化还原反应
    {"reactants": ["Cl2", "OH^-"], "products": ["ClO3^-", "Cl^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页56 
    {"reactants": ["P", "Cl2"], "products": ["PCl5"],
     "conditions": "点燃",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页56 
    {"reactants": ["Cl2", "P4"], "products": ["PCl3"],
     "conditions": "点燃",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页56 
    {"reactants": ["Cl2", "P4"], "products": ["PCl5"],
     "conditions": "点燃",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页56 
    {"reactants": ["Cl2", "PCl3"], "products": ["PCl5"],
     "conditions": "加热",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页56 
    {"reactants": ["Cl2", "SO2", "H2O"], "products": ["HCl", "H2SO4"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页56 
    {"reactants": ["Cl2", "SO3^2-", "H2O"], "products": ["SO4^2-", "Cl^-", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页56 
    {"reactants": ["Cl^-", "Cu^2+"], "products": ["Cu", "Cl2"],
     "conditions": "电解",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页56 Cl-
    {"reactants": ["Cl^-"], "products": ["e^-", "Cl2"],
     "conditions": "",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页56 Cl-
    {"reactants": ["Cl2O", "H2O"], "products": ["HClO"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页56 Cl2O
    {"reactants": ["ClO^-", "H^+"], "products": ["HClO"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页56 ClO-
    {"reactants": ["ClO^-", "H2O"], "products": ["OH^-", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页56 ClO-
    {"reactants": ["ClO4^-", "H^+"], "products": ["HClO4"],
     "conditions": "减压蒸馏",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页56 ClO4-
    {"reactants": ["Cl^-", "MnO2", "H^+"], "products": ["Mn^2+", "Cl2", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页56 阴极上阳离子的放电顺序
    {"reactants": ["Cr2O7^2-", "Fe^2+", "H^+"], "products": ["Cr^3+", "Fe^3+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页58 Cr2O7^2-
    {"reactants": ["Cr2O7^2-", "H2O"], "products": ["CrO4^2-", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页58 Cr2O7^2-
    {"reactants": ["Cr2O7^2-", "SO3^2-", "H^+"], "products": ["Cr^3+", "SO4^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页58 Cr2O7^2-
    {"reactants": ["Cu", "Fe^3+"], "products": ["Fe^2+", "Cu^2+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页58 Cu
    {"reactants": ["Cu", "FeCl3"], "products": ["FeCl2", "CuCl2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页58 Cu
    {"reactants": ["Cu", "H^+", "NO3^-"], "products": ["Cu^2+", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页58 Cu
    {"reactants": ["Cu", "H^+", "NO3^-"], "products": ["Cu^2+", "NO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页58 Cu
    {"reactants": ["Cu^2+", "Fe"], "products": ["Cu", "Fe^2+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页60 
    {"reactants": ["Cu^2+", "Mg"], "products": ["Mg^2+", "Cu"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页60 
    {"reactants": ["Cu(OH)2", "NH3·H2O"], "products": ["OH^-", "[Cu(NH3)4]^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [True, False, False, False, False]},   # 书页60 
    {"reactants": ["Cu^2+", "S^2-"], "products": ["CuS"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页60 
    {"reactants": ["Cu(NO3)2"], "products": ["Cu^2+", "NO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页60 Cu(NO3)2
    {"reactants": ["CuCl2"], "products": ["Cu^2+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页60 CuCl2
    {"reactants": ["CuCl2", "Fe"], "products": ["Cu", "FeCl2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页60 CuCl2
    {"reactants": ["CuCl2", "H2O"], "products": ["Cu(OH)2", "HCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页60 CuCl2
    {"reactants": ["H2O", "Cu^2+"], "products": ["Cu(OH)2", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页60 CuCl2
    {"reactants": ["CuCl2", "H2S"], "products": ["CuS", "HCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页60 CuCl2
    {"reactants": ["Cu(OH)2"], "products": ["Cu^2+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页62 Cu(OH)2
    {"reactants": ["Cu(OH)2", "HCHO"], "products": ["HCOOH", "Cu2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页62 Cu(OH)2
    {"reactants": ["Cu(OH)2", "HCHO", "NaOH"], "products": ["HCOONa", "Cu2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, False]},   # 书页62 Cu(OH)2
    {"reactants": ["Cu(OH)2", "HCHO"], "products": ["H2CO3", "Cu2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页62 Cu(OH)2
    {"reactants": ["Cu(OH)2", "HCHO", "NaOH"], "products": ["Na2CO3", "Cu2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, False]},   # 书页62 Cu(OH)2
    {"reactants": ["Cu(OH)2", "CH3CHO", "NaOH"], "products": ["CH3COONa", "Cu2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, False]},   # 书页62 Cu(OH)2
    {"reactants": ["Cu(OH)2", "CH3CH2CHO"], "products": ["Cu2O", "H2O", "CH3CH2COOH"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, True, False, False]},   # 书页62 Cu(OH)2
    {"reactants": ["Cu(OH)2", "CH3CH2CHO", "NaOH"], "products": ["CH3CH2COONa", "Cu2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, True, False]},   # 书页62 Cu(OH)2
    {"reactants": ["Cu(OH)2", "CH2OH-CHOH-CHO"], "products": ["CH2OH-CHOH-COOH", "Cu2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页62 Cu(OH)2
    {"reactants": ["CuO", "H^+"], "products": ["Cu^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页62 CuO
    {"reactants": ["CuO", "H2SO4"], "products": ["CuSO4·5H2O"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页62 CuO
    {"reactants": ["Cu(OH)2", "HCOOH"], "products": ["Cu2O", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页64 
    {"reactants": ["Cu(OH)2", "HCOOH"], "products": ["Cu^2+", "HCOO^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页64 
    {"reactants": ["Cu(OH)2", "HCOOH"], "products": ["(HCOO)2Cu", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页64 
    {"reactants": ["Cu(OH)2", "H^+"], "products": ["Cu^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页64 
    {"reactants": ["Cu(OH)2", "NH3"], "products": ["[Cu(NH3)4](OH)2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页64 
    {"reactants": ["Cu(OH)2", "NH3"], "products": ["[Cu(NH3)4]^2+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页64 
    {"reactants": ["CuSO4"], "products": ["Cu^2+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页64 CuSO4
    {"reactants": ["H2O"], "products": ["e^-", "H^+", "O2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页64 CuSO4
    {"reactants": ["OH^-"], "products": ["e^-", "H2O", "O2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页64 CuSO4
    {"reactants": ["CuSO4", "Na", "H2O"], "products": ["Cu(OH)2", "Na2SO4", "H2"],
     "conditions": "",
     "gas": [False, False, False, False, False, True], "precip": [False, False, False, True, False, False]},   # 书页66 
    {"reactants": ["CH4", "H2O"], "products": ["CO2", "H2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页66 CH4
    {"reactants": ["C16H34"], "products": ["C8H18", "C8H16"],
     "conditions": "催化剂,加热加压",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页68 C16H34
    {"reactants": ["C4H10"], "products": ["C2H6", "C2H4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页68 C4H10
    {"reactants": ["C7H16", "O2"], "products": ["CO2", "H2O"],
     "conditions": "催化剂",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页68 C7H16
    {"reactants": ["C8H18"], "products": ["C4H10", "C4H8"],
     "conditions": "催化剂,加热加压",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页68 C8H18
    {"reactants": ["CH2=CH2", "Br-Br"], "products": ["CH2Br-CH2Br"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页70 
    {"reactants": ["CH2=CH2", "H2"], "products": ["CH3CH3"],
     "conditions": "催化剂",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页70 
    {"reactants": ["CH2=CH2", "HBr"], "products": ["CH3CH2Br"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页70 
    {"reactants": ["CH2=CH2", "HCl"], "products": ["CH3CH2Cl"],
     "conditions": "催化剂",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页70 
    {"reactants": ["CH2=CH2", "H2O"], "products": ["CH3CH2OH"],
     "conditions": "催化剂",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页70 
    {"reactants": ["CH2=CHCH3", "Br2"], "products": ["CH3CHBr-CH2Br"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页72 
    {"reactants": ["CH2=CHCH3", "HBr"], "products": ["CH3-CHBr-CH3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页72 
    {"reactants": ["CnH2n", "X2"], "products": ["CnH2nX2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页72 CnH2n
    {"reactants": ["CH2=CHCH3", "H2O"], "products": ["CH3CH2CH2OH"],
     "conditions": "催化剂,加热加压",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页72 马氏规则（马尔科夫尼科夫规则）
    {"reactants": ["CH2=CHCH3", "H2O"], "products": ["CH3-CH(OH)-CH3"],
     "conditions": "催化剂,加热加压",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页72 马氏规则（马尔科夫尼科夫规则）
    {"reactants": ["H2O", "CH2=CH-CH3"], "products": ["CH3CH2CH2OH"],
     "conditions": "催化剂,加热加压",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页72 马氏规则（马尔科夫尼科夫规则）
    {"reactants": ["CH2=CHCH=CH2", "Br2"], "products": ["CH2BrCH=CHCH2Br"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页74 
    {"reactants": ["CH2=CHCH=CH2", "Br2"], "products": ["CH2BrCHBrCHBrCH2Br"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页74 
    {"reactants": ["CH3CH2Cl", "H2O"], "products": ["CH3CH2OH", "HCl"],
     "conditions": "加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页78 C2H5Cl
    {"reactants": ["CH3CH2Cl", "NaOH"], "products": ["C2H5OH", "NaCl"],
     "conditions": "H2O,加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页78 C2H5Cl
    {"reactants": ["CH3CH2Cl", "NaOH"], "products": ["CH2=CH2", "NaCl", "H2O"],
     "conditions": "乙醇,加热",
     "gas": [False, False, True, False, False], "precip": [False, False, False, False, False]},   # 书页78 卤代烃水解产物中卤离子的检验
    {"reactants": ["CH3CH2-Br"], "products": ["CH2=CH2", "HBr"],
     "conditions": "醇,加热",
     "gas": [False, True, False], "precip": [False, False, False]},   # 书页80 CH3CH2-Br
    {"reactants": ["CH3CH2-Br", "NaOH"], "products": ["CH2=CH2", "NaBr", "H2O"],
     "conditions": "醇,加热",
     "gas": [False, False, True, False, False], "precip": [False, False, False, False, False]},   # 书页80 CH3CH2-Br
    {"reactants": ["CH3CH2-Br", "H-OH"], "products": ["C2H5-OH", "HBr"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页80 CH3CH2-Br
    {"reactants": ["CH3CH2Br", "NaOH"], "products": ["C2H5OH", "NaBr"],
     "conditions": "H2O,加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页80 CH3CH2-Br
    {"reactants": ["CH3CH2-OH"], "products": ["CH2=CH2", "H2O"],
     "conditions": "浓硫酸,170℃",
     "gas": [False, True, False], "precip": [False, False, False]},   # 书页82 CH3CH2-OH
    {"reactants": ["CH3CH2-OH"], "products": ["CH3CH2-O-CH2CH3", "H2O"],
     "conditions": "浓硫酸,140℃",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页82 CH3CH2-OH
    {"reactants": ["CuO", "CH3CH2OH"], "products": ["Cu", "H2O", "CH3CHO"],
     "conditions": "加热",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页82 CH3CH2-OH
    {"reactants": ["CH3CH2-OH", "O2"], "products": ["CH3CHO", "H2O"],
     "conditions": "催化剂,加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页82 CH3CH2-OH
    {"reactants": ["CH3CH2X", "H2O"], "products": ["CH3CH2OH", "HX"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页82 CH3CH2-X
    {"reactants": ["CH3CH2I", "H2O"], "products": ["CH3CH2OH", "HI"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页82 CH3CH2I
    {"reactants": ["CH3OH", "CH3COOH"], "products": ["CH3COOCH3", "H2O"],
     "conditions": "浓硫酸,加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页82 CH3OH
    {"reactants": ["CH3CH2-OH", "CuO"], "products": ["CH3CHO", "Cu", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页84 CH3CH2-OH →(Cu,Δ) CH3CHO
    {"reactants": ["CH3CH2-OH", "CH3COOH"], "products": ["CH3COOC2H5", "H2O"],
     "conditions": "浓硫酸,加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页84 CH3CH2-OH →(Cu,Δ) CH3CHO
    {"reactants": ["CH3CH2-OH", "HBr"], "products": ["CH3CH2Br", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页84 CH3CH2-OH →(Cu,Δ) CH3CHO
    {"reactants": ["C2H5OH", "HCl"], "products": ["C2H5Cl", "H2O"],
     "conditions": "催化剂,加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页84 CH3CH2-OH →(Cu,Δ) CH3CHO
    {"reactants": ["CH3CH2-OH", "HO-NO2"], "products": ["CH3CH2ONO2", "H2O"],
     "conditions": "浓硫酸",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页84 CH3CH2-OH →(Cu,Δ) CH3CHO
    {"reactants": ["CH3CH2OH", "K"], "products": ["CH3CH2OK", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页84 CH3CH2-OH →(Cu,Δ) CH3CHO
    {"reactants": ["CH3CH2OH", "Na"], "products": ["CH3CH2ONa", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页84 CH3CH2-OH →(Cu,Δ) CH3CHO
    {"reactants": ["CH3CH2OH", "O2"], "products": ["CO2", "H2O"],
     "conditions": "点燃",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页84 CH3CH2-OH →(Cu,Δ) CH3CHO
    {"reactants": ["CH3CH2OH", "O2"], "products": ["CH3CHO", "H2O"],
     "conditions": "催化剂,加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页84 CH3CH2-OH →(Cu,Δ) CH3CHO
    {"reactants": ["RCH2OH", "O2"], "products": ["RCHO", "H2O"],
     "conditions": "Cu,加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页84 醇被催化氧化
    {"reactants": ["HOCH2CH2OH", "Na"], "products": ["NaOCH2CH2ONa", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页86 CH2OH-CH2OH
    {"reactants": ["ROH", "HX"], "products": ["RX", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页86 ROH
    {"reactants": ["CH3CH2ONa", "HCl"], "products": ["CH3CH2OH", "NaCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页88 CH3CH2ONa
    {"reactants": ["CH3CH2ONa", "H2O"], "products": ["CH3CH2OH", "NaOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页88 CH3CH2ONa
    {"reactants": ["CH3CH2O^-", "H2O"], "products": ["CH3CH2OH", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页88 CH3CH2O^-
    {"reactants": ["OH", "H2O"], "products": ["O^-", "H3O^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页88 苯-OH
    {"reactants": ["OH", "NaOH"], "products": ["ONa", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页90 
    {"reactants": ["OH", "OH^-"], "products": ["O^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页90 
    {"reactants": ["ONa"], "products": ["O^-", "Na^+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页90 苯-ONa
    {"reactants": ["ONa", "CO2", "H2O"], "products": ["OH", "NaHCO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页90 苯-ONa
    {"reactants": ["ONa", "CH3COOH"], "products": ["OH", "CH3COONa"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页90 苯-ONa
    {"reactants": ["ONa", "HCl"], "products": ["OH", "NaCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页90 苯-ONa
    {"reactants": ["ONa", "H2O"], "products": ["OH", "NaOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页90 苯-ONa
    {"reactants": ["O^-", "CO2", "H2O"], "products": ["OH", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页90 苯-O^-
    {"reactants": ["C6H5O^-", "H^+"], "products": ["C6H5OH"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页90 苯-O^-
    {"reactants": ["O^-", "H2O"], "products": ["OH", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页90 苯-O^-
    {"reactants": ["CH3CH2CHO", "H2"], "products": ["CH3CH2CH2OH"],
     "conditions": "催化剂,加热",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页92 CH3CH2CHO
    {"reactants": ["CH3CHO", "H2"], "products": ["CH3CH2OH"],
     "conditions": "催化剂,加热",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页92 CH3CHO
    {"reactants": ["CH3COOH"], "products": ["CH3COO^-", "H^+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "CO3^2-"], "products": ["CH3COO^-", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "CaCO3"], "products": ["Ca^2+", "CH3COO^-", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "CaCO3"], "products": ["Ca(CH3COO)2", "H2O", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "Ca(ClO)2"], "products": ["HClO", "Ca(CH3COO)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "CuO"], "products": ["Cu^2+", "CH3COO^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "CuO"], "products": ["Cu(CH3COO)2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "Cu(OH)2"], "products": ["Cu^2+", "H2O", "CH3COO^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "Cu(OH)2"], "products": ["Cu(CH3COO)2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "HCO3^-"], "products": ["CH3COO^-", "H2O", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "Mg"], "products": ["Mg^2+", "CH3COO^-", "H2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["CH3COOH", "Mg"], "products": ["(CH3COO)2Mg", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页94 CH3COOH
    {"reactants": ["HCOOH", "Mg"], "products": ["(HCOO)2Mg", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页94 HCOOH
    {"reactants": ["CH3COOH", "NH3·H2O"], "products": ["CH3COO^-", "NH4^+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页96 
    {"reactants": ["CH3COOH", "Na"], "products": ["CH3COO^-", "Na^+", "H2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页96 
    {"reactants": ["CH3COOH", "OH^-"], "products": ["CH3COO^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页96 
    {"reactants": ["CH3COOH", "Zn"], "products": ["Zn^2+", "CH3COO^-", "H2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页96 
    {"reactants": ["CH3COOH", "Zn"], "products": ["Zn(CH3COO)2", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页96 
    {"reactants": ["C17H33COOH", "H2"], "products": ["C17H35COOH"],
     "conditions": "催化剂,加热",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页96 C17H33COOH
    {"reactants": ["CH3-CH(OH)-COOH"], "products": ["CH2=CH-COOH", "H2O"],
     "conditions": "浓硫酸,加热",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页98         
    {"reactants": ["CH3CH(OH)COOH", "Fe"], "products": ["[CH3CH(OH)COO]2Fe", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页98         
    {"reactants": ["HO-C6H4-COOH", "NaHCO3"], "products": ["HO-C6H4-COONa", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页98 HO-C6H4-COOH(对位)
    {"reactants": ["Pb(Ac)2"], "products": ["PbAc^+", "Ac^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页100 (CH3COO)2Pb
    {"reactants": ["PbAc^+"], "products": ["Pb^2+", "Ac^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页100 (CH3COO)2Pb
    {"reactants": ["(CH3COO)2Pb", "H2S"], "products": ["PbS", "CH3COOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页100 (CH3COO)2Pb
    {"reactants": ["CH3COOK", "H2O"], "products": ["CH3COOH", "KOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页100 CH3COOK
    {"reactants": ["CH3COONH4", "H2O"], "products": ["CH3COOH", "NH3·H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页100 CH3COONH4
    {"reactants": ["CH3COONa"], "products": ["CH3COO^-", "Na^+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页100 CH3COONa
    {"reactants": ["NaAc", "HCl"], "products": ["HAc", "NaCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页100 CH3COONa
    {"reactants": ["CH3COONa", "NaOH"], "products": ["CH4", "Na2CO3"],
     "conditions": "CaO,加热",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页100 CH3COONa
    {"reactants": ["CH3COO^-", "H^+"], "products": ["CH3COOH"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页100 CH3COO^-
    {"reactants": ["CH3COO^-", "HF"], "products": ["CH3COOH", "F^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页100 CH3COO^-
    {"reactants": ["CH3COO^-", "H2O"], "products": ["CH3COOH", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页100 CH3COO^-
    {"reactants": ["CH3COO^-", "NH4^+", "H2O"], "products": ["CH3COOH", "NH3·H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页100 CH3COO^-
    {"reactants": ["HCOONa", "H2O"], "products": ["HCOOH", "NaOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页100 HCOONa
    {"reactants": ["HCOO^-", "H^+"], "products": ["HCOOH"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页100 HCOO^-
    {"reactants": ["C17H35COONa", "H2O"], "products": ["C17H35COOH", "NaOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页102 C17H35COONa
    {"reactants": ["C17H35COO^-", "Mg^2+"], "products": ["Mg(C17H35COO)2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页102 C17H35COO^-
    {"reactants": ["CH3COOC2H5", "H2O"], "products": ["CH3COOH", "HO-C2H5"],
     "conditions": "无机酸,加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页102 CH3COOC2H5
    {"reactants": ["CH3COOC2H5", "OH^-"], "products": ["CH3COO^-", "C2H5OH"],
     "conditions": "加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页102 CH3COOC2H5
    {"reactants": ["HCOOCH2CH3", "NaOH"], "products": ["HCOONa", "C2H5OH"],
     "conditions": "加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页102 酯的水解
    {"reactants": ["HPO3", "H2O"], "products": ["H3PO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页104               
    {"reactants": ["CH2OH(CHOH)4CHO", "[Ag(NH3)2]^+", "OH^-"], "products": ["CH2OH(CHOH)4COO^-", "NH4^+", "Ag", "NH3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False, False, False], "precip": [False, False, False, False, False, True, False, False]},   # 书页106 
    {"reactants": ["CH2OH(CHOH)4CHO", "Ag(NH3)2OH"], "products": ["Ag", "CH2OH(CHOH)4COOH", "NH3", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False], "precip": [False, False, True, False, False, False]},   # 书页106 
    {"reactants": ["CH2OH-CHOH-CHO", "Ag(NH3)2OH"], "products": ["CH2OH-CHOH-COONH4", "NH3", "H2O", "Ag"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, True]},   # 书页106 
    {"reactants": ["C12H22O11"], "products": ["C", "H2O"],
     "conditions": "浓硫酸",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页106 C12H22O11
    {"reactants": ["F2", "Na"], "products": ["NaF"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页110 F2
    {"reactants": ["F2", "SiO2"], "products": ["SiF4", "O2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页110 F2
    {"reactants": ["F^-", "H^+"], "products": ["HF"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页110 F^-
    {"reactants": ["F^-", "H2O"], "products": ["HF", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页110 F^-
    {"reactants": ["Fe"], "products": ["e^-", "Fe^2+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页110 Fe
    {"reactants": ["Fe", "O2", "H2O"], "products": ["Fe(OH)3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页110 Fe
    {"reactants": ["Fe", "Fe^3+"], "products": ["Fe^2+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页110 Fe
    {"reactants": ["Zn", "FeCl3"], "products": ["ZnCl2", "Fe"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页110 Fe^3+和金属的反应
    {"reactants": ["Fe^3+", "Ag"], "products": ["Fe^2+", "Ag^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页110 Fe^3+和金属的反应
    {"reactants": ["Fe", "Fe2(SO4)3"], "products": ["FeSO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页110 Fe^3+和金属的反应
    {"reactants": ["Fe", "H^+", "NO3^-"], "products": ["Fe^2+", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页110 Fe^3+和金属的反应
    {"reactants": ["Fe", "H^+", "NO3^-"], "products": ["Fe^3+", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页110 Fe^3+和金属的反应
    {"reactants": ["Fe", "HBr"], "products": ["FeBr2", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页110 Fe^3+和金属的反应
    {"reactants": ["Fe", "HI"], "products": ["FeI2", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页110 Fe^3+和金属的反应
    {"reactants": ["Fe", "HNO3"], "products": ["Fe(NO3)3", "NO2", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页112 
    {"reactants": ["Fe", "H2SO4"], "products": ["FeSO4", "SO2", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页112 
    {"reactants": ["Fe", "H2SO4"], "products": ["Fe2(SO4)3", "SO2", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页112 
    {"reactants": ["Fe", "O2"], "products": ["FeO"],
     "conditions": "高温",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页112 
    {"reactants": ["Fe", "O2", "H2O"], "products": ["Fe(OH)2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, True]},   # 书页112 
    {"reactants": ["Fe^2+", "[Fe(CN)6]^3-"], "products": ["Fe3[Fe(CN)6]2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页112 Fe^2+
    {"reactants": ["Fe^2+", "H^+", "NO3^-"], "products": ["Fe^3+", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页112 Fe^2+
    {"reactants": ["Fe^2+", "H2O", "O2"], "products": ["Fe(OH)3", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页112 Fe^2+
    {"reactants": ["Fe^2+", "H2O2", "H^+"], "products": ["Fe^3+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页112 Fe^2+
    {"reactants": ["Fe^2+", "MnO4^-", "H^+"], "products": ["Fe^3+", "Mn^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页114 
    {"reactants": ["Fe^2+", "NH3·H2O"], "products": ["Fe(OH)2", "NH4^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页114 
    {"reactants": ["Fe^3+", "HCO3^-"], "products": ["Fe(OH)3", "CO2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, True, False]},   # 书页114 Fe^3+
    {"reactants": ["Fe^3+", "H2O"], "products": ["Fe(OH)3", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页114 Fe^3+
    {"reactants": ["Fe^3+", "H2S"], "products": ["Fe^2+", "S", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页114 Fe^3+
    {"reactants": ["Fe^3+", "I^-"], "products": ["Fe^2+", "I2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页114 Fe^3+
    {"reactants": ["Fe^3+", "NH3·H2O"], "products": ["Fe(OH)3", "NH4^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页114 Fe^3+
    {"reactants": ["Fe^3+", "Na", "H2O"], "products": ["Fe(OH)3", "H2", "Na^+"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, True, False, False]},   # 书页114 Fe^3+
    {"reactants": ["Na", "H2O"], "products": ["Na^+", "OH^-", "H2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页114 Fe^3+
    {"reactants": ["Fe^3+", "S^2-"], "products": ["Fe^2+", "S"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, True]},   # 书页114 Fe^3+
    {"reactants": ["Fe^3+", "SCN^-"], "products": ["Fe(SCN)3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页114 Fe^3+
    {"reactants": ["Fe^3+", "SCN^-"], "products": ["[Fe(SCN)3]"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页114 Fe^3+
    {"reactants": ["Fe^3+", "SO3^2-", "H2O"], "products": ["Fe^2+", "SO4^2-", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页114 Fe^3+
    {"reactants": ["Fe^2+", "Zn"], "products": ["Zn^2+", "Fe"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页114 制备能存放较长时间的氢氧化亚铁的方法
    {"reactants": ["FeCl2", "HNO3"], "products": ["FeCl3", "NO", "H2O", "Fe(NO3)3"],
     "conditions": "",
     "gas": [False, False, False, True, False, False], "precip": [False, False, False, False, False, False]},   # 书页116 
    {"reactants": ["FeCl2", "NH3·H2O"], "products": ["Fe(OH)2", "NH4Cl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页116 
    {"reactants": ["FeCl2", "Zn"], "products": ["Fe", "ZnCl2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页116 
    {"reactants": ["Fe^3+", "SCN^-"], "products": ["[Fe(SCN)]^2+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页116 FeCl3
    {"reactants": ["FeCl3", "NH3·H2O"], "products": ["Fe(OH)3", "NH4Cl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页116 FeCl3
    {"reactants": ["FeCl3", "NaI"], "products": ["FeCl2", "I2", "NaCl"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页116 FeCl3
    {"reactants": ["FeCl3", "Na2S"], "products": ["FeCl2", "NaCl", "S"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, True]},   # 书页116 FeCl3
    {"reactants": ["Fe(OH)2", "H^+"], "products": ["Fe^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页118 Fe(OH)2
    {"reactants": ["Fe2O3", "Al"], "products": ["Fe", "Al2O3"],
     "conditions": "高温",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页118 Fe2O3
    {"reactants": ["Fe2O3", "C"], "products": ["CO2", "Fe"],
     "conditions": "高温",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页118 Fe2O3
    {"reactants": ["Fe2O3", "H^+"], "products": ["Fe^3+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页118 Fe2O3
    {"reactants": ["Fe2O3", "HI"], "products": ["FeI2", "I2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页118 Fe2O3
    {"reactants": ["Fe3O4", "C"], "products": ["Fe", "CO2"],
     "conditions": "加热",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页118 Fe3O4
    {"reactants": ["Fe3O4", "H2"], "products": ["Fe", "H2O"],
     "conditions": "高温",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页118 Fe3O4
    {"reactants": ["Fe3O4", "H^+"], "products": ["Fe^2+", "Fe^3+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页118 Fe3O4
    {"reactants": ["Fe3O4", "HI"], "products": ["FeI2", "I2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页118 Fe3O4
    {"reactants": ["Fe3O4", "HNO3"], "products": ["Fe(NO3)3", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页118 Fe3O4
    {"reactants": ["FeO", "Al"], "products": ["Fe", "Al2O3"],
     "conditions": "高温",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页118 FeO
    {"reactants": ["FeO", "C"], "products": ["CO", "Fe"],
     "conditions": "高温",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页118 FeO
    {"reactants": ["FeO", "C"], "products": ["CO2", "Fe"],
     "conditions": "高温",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页118 FeO
    {"reactants": ["FeO", "CO"], "products": ["Fe", "CO2"],
     "conditions": "加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页118 FeO
    {"reactants": ["FeO", "H2"], "products": ["Fe", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页118 FeO
    {"reactants": ["FeO", "H^+"], "products": ["Fe^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页118 FeO
    {"reactants": ["FeO", "HI"], "products": ["FeI2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页118 FeO
    {"reactants": ["FeO", "HNO3"], "products": ["Fe(NO3)3", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页118 FeO
    {"reactants": ["FeO", "O2"], "products": ["Fe3O4"],
     "conditions": "高温",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页118 FeO
    {"reactants": ["Fe(OH)2", "HI"], "products": ["FeI2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页120 
    {"reactants": ["Fe(OH)2", "HNO3"], "products": ["Fe(NO3)3", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页120 
    {"reactants": ["Fe(OH)3"], "products": ["Fe^3+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页120 Fe(OH)3
    {"reactants": ["Fe(OH)3", "H^+"], "products": ["Fe^3+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页120 Fe(OH)3
    {"reactants": ["Fe(OH)3", "HI"], "products": ["FeI2", "I2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页120 Fe(OH)3
    {"reactants": ["Fe(OH)3", "I^-", "H^+"], "products": ["Fe^2+", "I2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页120 Fe(OH)3
    {"reactants": ["FeS", "H^+"], "products": ["Fe^2+", "H2S"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页120 FeS
    {"reactants": ["FeSO4", "KMnO4", "H2SO4"], "products": ["Fe2(SO4)3", "K2SO4", "MnSO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False, False], "precip": [False, False, False, False, False, False, False]},   # 书页120 FeSO4
    {"reactants": ["FeSO4", "NH3·H2O"], "products": ["Fe(OH)2", "(NH4)2SO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页120 FeSO4
    {"reactants": ["Fe2(SO4)3"], "products": ["Fe^3+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页122 Fe2(SO4)3
    {"reactants": ["H2"], "products": ["e^-", "H^+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页122 H2
    {"reactants": ["H2", "Li"], "products": ["LiH"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页124 
    {"reactants": ["LiH", "TiO2"], "products": ["Ti", "LiOH"],
     "conditions": "高温",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页124 
    {"reactants": ["H2", "OH^-"], "products": ["e^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页124 化学反应方向的判断
    {"reactants": ["H^+", "HCO3^-"], "products": ["CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页126 H^+
    {"reactants": ["H3PO4"], "products": ["H2PO4^-", "H^+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页126 H^+
    {"reactants": ["H^+", "HPO4^2-"], "products": ["H2PO4^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页128 
    {"reactants": ["H^+", "HS^-"], "products": ["H2S"],
     "conditions": "",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页128 
    {"reactants": ["H^+", "HSO3^-"], "products": ["H2O", "SO2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "I^-"], "products": ["H2", "I2"],
     "conditions": "电解",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "Mg"], "products": ["Mg^2+", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "MgCO3"], "products": ["Mg^2+", "H2O", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "MgO"], "products": ["Mg^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "Mg(OH)2"], "products": ["H2O", "Mg^2+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "MnO4^-", "H2O2"], "products": ["Mn^2+", "O2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "MnO4^-", "SO3^2-"], "products": ["Mn^2+", "SO4^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页128 
    {"reactants": ["MnO4^-", "SO3^2-", "H2O"], "products": ["MnO2", "SO4^2-", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页128 
    {"reactants": ["MnO4^-", "SO3^2-", "OH^-"], "products": ["MnO4^2-", "SO4^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "NH3"], "products": ["NH4^+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页128 
    {"reactants": ["H^+", "NH3·H2O"], "products": ["H2O", "NH4^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "NO2^-"], "products": ["HNO2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页128 
    {"reactants": ["H^+", "NO3^-", "I^-"], "products": ["NO2", "I2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False, False], "precip": [False, False, False, False, False, False]},   # 书页128 
    {"reactants": ["HNO3", "I2"], "products": ["HIO3", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "Na"], "products": ["Na^+", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "Na2O"], "products": ["Na^+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "Na2O2"], "products": ["H2O", "Na^+", "O2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页128 
    {"reactants": ["Na2O2", "H^+"], "products": ["H2O2", "Na^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页128 
    {"reactants": ["H^+", "H2PO4^-"], "products": ["H3PO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页128 
    {"reactants": ["H^+", "S^2-"], "products": ["HS^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页130 
    {"reactants": ["S^2-", "H^+"], "products": ["H2S"],
     "conditions": "",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页130 
    {"reactants": ["H^+", "SO3^2-"], "products": ["HSO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页130 
    {"reactants": ["SO3^2-", "H^+"], "products": ["SO2", "H2O"],
     "conditions": "",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页130 
    {"reactants": ["H^+", "SO3^2-", "S^2-"], "products": ["S", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页130 
    {"reactants": ["H^+", "S2O3^2-"], "products": ["S", "H2SO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页130 
    {"reactants": ["H^+", "S2O3^2-"], "products": ["S", "SO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, True, False, False]},   # 书页130 
    {"reactants": ["H^+", "SiO3^2-"], "products": ["H2SiO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页130 
    {"reactants": ["SiO3^2-", "H^+", "H2O"], "products": ["H4SiO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, True]},   # 书页130 
    {"reactants": ["Zn(OH)2", "OH^-"], "products": ["[Zn(OH)4]^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页130 
    {"reactants": ["H2CO3"], "products": ["H^+", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页130 H2CO3
    {"reactants": ["HAlO2"], "products": ["H^+", "AlO2^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页130 HAlO2
    {"reactants": ["Al(OH)3"], "products": ["HAlO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页130 HAlO2
    {"reactants": ["HBr", "CH3CH2OH"], "products": ["CH3CH2Br", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页130 HBr
    {"reactants": ["HBr", "Mg"], "products": ["MgBr2", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页130 HBr
    {"reactants": ["HBr", "Na2CO3"], "products": ["NaBr", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页130 HBr
    {"reactants": ["HCN"], "products": ["CN^-", "H^+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页130 HCN
    {"reactants": ["HCO3^-"], "products": ["H^+", "CO3^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页132 
    {"reactants": ["HCO3^-", "Mg^2+", "OH^-"], "products": ["Mg(OH)2", "CO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, True, False, False]},   # 书页132 HCO3^-
    {"reactants": ["Mg^2+", "HCO3^-", "OH^-"], "products": ["MgCO3", "CO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, True, False, False]},   # 书页132 HCO3^-
    {"reactants": ["HCO3^-", "OH^-"], "products": ["CO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页132 HCO3^-
    {"reactants": ["HCO3^-", "SO2"], "products": ["HSO3^-", "CO2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页132 HCO3^-
    {"reactants": ["HCl"], "products": ["H2", "Cl2"],
     "conditions": "电解",
     "gas": [False, True, True], "precip": [False, False, False]},   # 书页132 浓盐酸
    {"reactants": ["HCl"], "products": ["H^+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页132 浓盐酸
    {"reactants": ["HCl", "LiOH"], "products": ["LiCl", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页134 
    {"reactants": ["HCl", "MgCO3"], "products": ["MgCl2", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页134 
    {"reactants": ["HCl", "(NH4)2CO3"], "products": ["CO2", "H2O", "NH4Cl"],
     "conditions": "",
     "gas": [False, False, True, False, False], "precip": [False, False, False, False, False]},   # 书页134 
    {"reactants": ["HCl", "Na"], "products": ["NaCl", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页134 
    {"reactants": ["HCl", "Na2CO3"], "products": ["NaCl", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页134 
    {"reactants": ["HCl", "Na2CO3"], "products": ["NaCl", "NaHCO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页136 
    {"reactants": ["NaHCO3", "HCl"], "products": ["NaCl", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页136 
    {"reactants": ["HCl", "Na2O2"], "products": ["NaCl", "H2O", "O2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页136 
    {"reactants": ["HCl", "Na3PO4"], "products": ["H3PO4", "NaCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页136 
    {"reactants": ["HCl", "Na2SiO3"], "products": ["H2SiO3", "NaCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页136 
    {"reactants": ["Na2SiO3", "HCl", "H2O"], "products": ["H4SiO4", "NaCl"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页136 
    {"reactants": ["H4SiO4"], "products": ["H2SiO3", "H2O"],
     "conditions": "干燥空气中",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页136 
    {"reactants": ["HCl", "Si"], "products": ["SiHCl3", "H2"],
     "conditions": "高温",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页136 
    {"reactants": ["HCl", "ZnO"], "products": ["ZnCl2·H2O"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页136 
    {"reactants": ["HClO"], "products": ["H^+", "ClO^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页136 HClO
    {"reactants": ["HClO", "H2SO3"], "products": ["H2SO4", "HCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页136 HClO
    {"reactants": ["HClO", "SO3^2-"], "products": ["SO4^2-", "Cl^-", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页136 HClO
    {"reactants": ["HDS", "H2O"], "products": ["HDO", "H2S"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页138 HDS
    {"reactants": ["HF"], "products": ["F^-", "H^+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页138 HF
    {"reactants": ["HF", "H2O"], "products": ["F^-", "H3O^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页138 HF
    {"reactants": ["HF", "OH^-"], "products": ["F^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页138 HF
    {"reactants": ["HF", "Si"], "products": ["SiF4", "H2"],
     "conditions": "",
     "gas": [False, False, True, True], "precip": [False, False, False, False]},   # 书页138 HF
    {"reactants": ["HI", "FeCl3"], "products": ["FeCl2", "HCl", "I2"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页138 HI
    {"reactants": ["HNO2"], "products": ["H^+", "NO2^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页138 HNO2
    {"reactants": ["HNO2", "O2"], "products": ["HNO3"],
     "conditions": "微生物",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页138 HNO2
    {"reactants": ["HNO3"], "products": ["H^+", "NO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页138 浓硝酸
    {"reactants": ["HNO3"], "products": ["H2O", "NO2", "O2"],
     "conditions": "加热或光照",
     "gas": [False, False, True, True], "precip": [False, False, False, False]},   # 书页138 浓硝酸
    {"reactants": ["HNO3", "Mg"], "products": ["Mg(NO3)2", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页140 
    {"reactants": ["HNO3", "Mg(OH)2"], "products": ["Mg(NO3)2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页140 
    {"reactants": ["HNO3", "NH4HCO3"], "products": ["NH4NO3", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页140 
    {"reactants": ["HNO3", "S"], "products": ["H2SO4", "NO"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页140 
    {"reactants": ["HNO3", "S"], "products": ["SO2", "NO", "H2O"],
     "conditions": "",
     "gas": [False, False, True, True, False], "precip": [False, False, False, False, False]},   # 书页140 
    {"reactants": ["HNO3", "SO2"], "products": ["H2SO4", "NO2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页140 
    {"reactants": ["H2O"], "products": ["H^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页142 
    {"reactants": ["H2O"], "products": ["H3O^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页142 
    {"reactants": ["H2O", "H2O"], "products": ["H3O^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页142 
    {"reactants": ["H2O", "C6H5OH"], "products": ["C6H5O^-", "H3O^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页144 
    {"reactants": ["H2O", "C6H5O^-"], "products": ["C6H5OH", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页144 
    {"reactants": ["H2O", "C6H5O^-", "CO2"], "products": ["C6H5OH", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页144 
    {"reactants": ["H2O", "C6H5ONa"], "products": ["C6H5OH", "NaOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页144 
    {"reactants": ["H2O", "Fe2(SO4)3"], "products": ["Fe(OH)3", "H2SO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页146 
    {"reactants": ["H2O", "C6H5ONa", "SO2"], "products": ["C6H5OH", "Na2SO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页146 
    {"reactants": ["H2O", "HCOOC2H5"], "products": ["HCOOH", "C2H5OH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页146 
    {"reactants": ["H2PO4^-"], "products": ["H^+", "HPO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页146 
    {"reactants": ["HPO4^2-"], "products": ["H^+", "PO4^3-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页146 
    {"reactants": ["H3PO4"], "products": ["H^+", "H2PO4^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页148 
    {"reactants": ["H2O", "HPO4^2-"], "products": ["H2PO4^-", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2PO4^-", "H2O"], "products": ["H3PO4", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "HS^-"], "products": ["H2S", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "HS^-"], "products": ["H3O^+", "S^2-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "H2SO3", "I2"], "products": ["H2SO4", "HI"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页148 
    {"reactants": ["I2", "SO2", "H2O"], "products": ["H2SO4", "HI"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "H2SO4"], "products": ["H3O^+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2SO4"], "products": ["H^+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页148 
    {"reactants": ["H2O", "I2"], "products": ["HI", "HIO"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "IBr"], "products": ["HIO", "HBr"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "Li2C2"], "products": ["LiOH", "C2H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "Mg", "NH4^+"], "products": ["Mg^2+", "NH3·H2O", "H2"],
     "conditions": "",
     "gas": [False, False, False, False, False, True], "precip": [False, False, False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "Mg2C3"], "products": ["Mg(OH)2", "C3H4"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "MgCO3"], "products": ["Mg(OH)2", "CO2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页148 
    {"reactants": ["H2O", "NH3"], "products": ["NH4^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "NH3", "AgNO3"], "products": ["AgOH", "NH4NO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页150 
    {"reactants": ["H2O", "NH4^+"], "products": ["NH3·H2O", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["NH4^+", "SiO3^2-"], "products": ["H2SiO3", "NH3"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, True, False]},   # 书页150 
    {"reactants": ["H2O", "NH4NO3"], "products": ["NH3·H2O", "HNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "Na", "Mg^2+"], "products": ["Na^+", "Mg(OH)2", "H2"],
     "conditions": "",
     "gas": [False, False, False, False, False, True], "precip": [False, False, False, False, True, False]},   # 书页150 
    {"reactants": ["H2O", "NaAlO2", "H2SO4"], "products": ["Al(OH)3", "Na2SO4"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页150 
    {"reactants": ["H2O", "NaClO"], "products": ["NaOH", "HClO"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "NaH2PO4"], "products": ["H3PO4", "NaOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "Na2HPO4"], "products": ["NaH2PO4", "NaOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "Na2O"], "products": ["Na^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "Na2O2"], "products": ["Na^+", "OH^-", "O2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "P4O10"], "products": ["HPO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页150 
    {"reactants": ["H2O", "P4O10"], "products": ["H3PO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页150 
    {"reactants": ["H2O", "PO4^3-"], "products": ["OH^-", "HPO4^2-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "S^2-"], "products": ["HS^-", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "SO2", "KMnO4"], "products": ["MnSO4", "K2SO4", "H2SO4"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "SO2", "NH3"], "products": ["(NH4)2SO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页150 
    {"reactants": ["H2O", "SO3^2-", "I2"], "products": ["SO4^2-", "I^-", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页152 
    {"reactants": ["H2O", "SO3^2-", "SO2"], "products": ["HSO3^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页152 
    {"reactants": ["H2O", "Zn", "MnO2"], "products": ["MnOOH", "Zn(OH)2"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页152 
    {"reactants": ["H2O", "ZnC2"], "products": ["Zn(OH)2", "C2H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页152 
    {"reactants": ["H2O2", "H2SO3"], "products": ["H2SO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页152 H2O2
    {"reactants": ["H3O^+", "NH3"], "products": ["NH4^+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页152 H3O+
    {"reactants": ["H3O^+", "OH^-"], "products": ["H2O"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页152 H3O+
    {"reactants": ["NH3", "H3PO4"], "products": ["(NH4)2HPO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页152 磷酸和氨气反应
    {"reactants": ["NH3", "H3PO4"], "products": ["(NH4)3PO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页152 磷酸和氨气反应
    {"reactants": ["H3PO4", "NH3·H2O"], "products": ["NH4^+", "H2PO4^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页152 磷酸和氨气反应
    {"reactants": ["NH3·H2O", "H3PO4"], "products": ["NH4^+", "HPO4^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页152 磷酸和氨水反应
    {"reactants": ["NH3·H2O", "H3PO4"], "products": ["(NH4)3PO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页152 磷酸和氨水反应
    {"reactants": ["H3PO4", "NH3·H2O"], "products": ["NH4H2PO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页152 磷酸和氨水反应
    {"reactants": ["H3PO4", "NH3·H2O"], "products": ["(NH4)2HPO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页152 磷酸和氨水反应
    {"reactants": ["H3PO4", "NH3"], "products": ["NH4H2PO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页152 磷酸的电离
    {"reactants": ["H3PO4", "NaOH"], "products": ["NaH2PO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页154 
    {"reactants": ["H2PO4^-", "OH^-"], "products": ["HPO4^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页154 H2PO4-
    {"reactants": ["H2S"], "products": ["H^+", "HS^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页154 H2S
    {"reactants": ["HS^-"], "products": ["H^+", "S^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页154 H2S
    {"reactants": ["H2S", "Cu^2+"], "products": ["CuS", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页154 H2S
    {"reactants": ["HPO4^2-", "H2O"], "products": ["H3O^+", "PO4^3-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页154 HPO42-
    {"reactants": ["NaOH", "H3PO4"], "products": ["Na2HPO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页154 磷酸和氢氧化钠反应
    {"reactants": ["H3PO4", "OH^-"], "products": ["H2PO4^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页154 磷酸和氢氧化钠反应
    {"reactants": ["OH^-", "H3PO4"], "products": ["HPO4^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页154 磷酸和氢氧化钠反应
    {"reactants": ["OH^-", "H3PO4"], "products": ["PO4^3-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页154 磷酸和氢氧化钠反应
    {"reactants": ["H2S", "H2SO3"], "products": ["S", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页156 
    {"reactants": ["H2S", "H2SO4"], "products": ["S", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页156 
    {"reactants": ["H2S", "H2SO4"], "products": ["S", "SO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, True, False, False]},   # 书页156 
    {"reactants": ["H2S", "NH3"], "products": ["NH4HS"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页156 
    {"reactants": ["H2S", "NH3"], "products": ["(NH4)2S"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页156 
    {"reactants": ["H2S", "NH3·H2O"], "products": ["NH4HS", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页156 
    {"reactants": ["H2S", "NaOH"], "products": ["NaHS", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页156 
    {"reactants": ["H2S", "O2"], "products": ["H2O", "S"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, True]},   # 书页156 
    {"reactants": ["OH^-", "HS^-"], "products": ["S^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页156 
    {"reactants": ["OH^-", "H2S"], "products": ["S^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页156 
    {"reactants": ["H2S", "X2"], "products": ["H^+", "X^-", "S"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, True]},   # 书页156 
    {"reactants": ["H2SO3"], "products": ["H^+", "HSO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页158 H2SO3
    {"reactants": ["HSO3^-"], "products": ["H^+", "SO3^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页158 H2SO3
    {"reactants": ["H2SO3"], "products": ["SO2", "H2O"],
     "conditions": "加热",
     "gas": [False, True, False], "precip": [False, False, False]},   # 书页158 H2SO3
    {"reactants": ["H2SO3", "NH3·H2O"], "products": ["NH4^+", "SO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页158 H2SO3
    {"reactants": ["H2SO3", "NH3·H2O"], "products": ["NH4HSO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页158 H2SO3
    {"reactants": ["H2SO3", "O2"], "products": ["H2SO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页158 H2SO3
    {"reactants": ["H2SO3", "OH^-"], "products": ["HSO3^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页158 H2SO3
    {"reactants": ["OH^-", "HSO3^-"], "products": ["SO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页158 H2SO3
    {"reactants": ["OH^-", "H2SO3"], "products": ["SO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页158 H2SO3
    {"reactants": ["HSO3^-", "H^+"], "products": ["H2SO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页158 HSO3-
    {"reactants": ["H2SO4"], "products": ["H^+", "HSO4^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页158 硫酸的电离
    {"reactants": ["H2SO4", "H2O"], "products": ["H3O^+", "HSO4^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页158 硫酸的电离
    {"reactants": ["HSO4^-"], "products": ["H^+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页158 硫酸的电离
    {"reactants": ["H2SO4", "C"], "products": ["SO2", "CO2", "H2O"],
     "conditions": "加热",
     "gas": [False, False, True, True, False], "precip": [False, False, False, False, False]},   # 书页158 硫酸的电离
    {"reactants": ["H2SO4", "H2S"], "products": ["SO2", "H2O"],
     "conditions": "加热",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "KHCO3"], "products": ["K2SO4", "H2O", "CO2"],
     "conditions": "",
     "gas": [False, False, False, False, True], "precip": [False, False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "KOH"], "products": ["H2O", "K2SO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "K2S"], "products": ["K2SO4", "H2S"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "(NH4)2SO3"], "products": ["(NH4)2SO4", "SO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "NO3^-", "Cu"], "products": ["Cu^2+", "SO4^2-", "H2O", "NO2"],
     "conditions": "加热",
     "gas": [False, False, False, False, False, False, True], "precip": [False, False, False, False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "Na"], "products": ["Na2SO4", "H2"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "NaCl"], "products": ["Na2SO4", "HCl"],
     "conditions": "加热",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "NaOH"], "products": ["NaHSO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "Na3PO4"], "products": ["H3PO4", "Na2SO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页160 
    {"reactants": ["H2SO4", "Na2S2O3"], "products": ["S", "SO2", "Na2SO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False, False], "precip": [False, False, True, False, False, False]},   # 书页160 
    {"reactants": ["H2SiO3", "NaOH"], "products": ["Na2SiO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页162 
    {"reactants": ["H2SiO3", "OH^-"], "products": ["SiO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页162 
    {"reactants": ["HX", "NaOH"], "products": ["NaX", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页162 HX
    {"reactants": ["Hb", "CO"], "products": ["Hb·CO"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页162 Hb
    {"reactants": ["Hb", "O2"], "products": ["Hb·O2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页162 Hb
    {"reactants": ["Hg(NO3)2", "H2S"], "products": ["HgS", "HNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页162 Hg(NO3)2
    {"reactants": ["Hg^2+", "H2S"], "products": ["HgS", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页162 Hg2+
    {"reactants": ["Hg^2+", "S^2-"], "products": ["HgS"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页162 Hg2+
    {"reactants": ["Hg", "O2"], "products": ["HgO"],
     "conditions": "加热",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页164 
    {"reactants": ["I2", "S^2-"], "products": ["I^-", "S"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页164 2Al+3Cl2
    {"reactants": ["I2", "Na"], "products": ["NaI"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页164 I2
    {"reactants": ["IO3^-", "I^-", "H^+"], "products": ["I2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页164 IO3-
    {"reactants": ["KAl(SO4)2"], "products": ["K^+", "Al^3+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页166 KAl(SO4)2
    {"reactants": ["KCl"], "products": ["K^+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页166 KCl
    {"reactants": ["KCl", "H2O"], "products": ["H2", "Cl2", "KOH"],
     "conditions": "电解",
     "gas": [False, False, True, True, False], "precip": [False, False, False, False, False]},   # 书页166 KCl
    {"reactants": ["KHCO3"], "products": ["K2CO3", "H2O", "CO2"],
     "conditions": "加热",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页166 KHCO3
    {"reactants": ["KHSO4"], "products": ["K^+", "H^+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页166 KHSO4
    {"reactants": ["KI", "FeCl3"], "products": ["FeCl2", "KCl", "I2"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页166 KI
    {"reactants": ["KMnO4"], "products": ["K^+", "MnO4^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页168 KMnO4
    {"reactants": ["KNO3"], "products": ["K^+", "NO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页168 KNO3
    {"reactants": ["KOH"], "products": ["K^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页168 KOH
    {"reactants": ["KOH", "FeCl2"], "products": ["Fe(OH)2", "KCl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页168 KOH
    {"reactants": ["Li", "S"], "products": ["Li2S"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页170 Li
    {"reactants": ["CH3COOH"], "products": ["(CH3COO)2", "H2"],
     "conditions": "",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页170 Mg
    {"reactants": ["Mg", "NH4^+"], "products": ["Mg^2+", "NH3", "H2"],
     "conditions": "",
     "gas": [False, False, False, True, True], "precip": [False, False, False, False, False]},   # 书页170 Mg
    {"reactants": ["Mg(HCO3)2"], "products": ["MgCO3", "CO2", "H2O"],
     "conditions": "加热",
     "gas": [False, False, True, False], "precip": [False, True, False, False]},   # 书页172 Mg(HCO3)2
    {"reactants": ["Mg(HCO3)2", "NaOH"], "products": ["Mg(OH)2", "H2O", "Na2CO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, True, False, False]},   # 书页172 Mg(HCO3)2
    {"reactants": ["OH^-", "Mg^2+", "HCO3^-"], "products": ["MgCO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页172 Mg(HCO3)2
    {"reactants": ["MgCO3", "NaOH"], "products": ["Mg(OH)2", "Na2CO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页172 Mg(HCO3)2
    {"reactants": ["Mg^2+", "NH3·H2O"], "products": ["Mg(OH)2", "NH4^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页172 Mg2+
    {"reactants": ["Mg^2+", "OH^-"], "products": ["Mg(OH)2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页172 Mg2+
    {"reactants": ["MgCO3", "H2O"], "products": ["Mg(OH)2", "CO2"],
     "conditions": "加热",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页172 MgCO3
    {"reactants": ["MgCl2"], "products": ["Mg^2+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页172 MgCl2
    {"reactants": ["Mg^2+", "Cl^-"], "products": ["Mg", "Cl2"],
     "conditions": "电解",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页172 MgCl2
    {"reactants": ["MgCl2", "NH3·H2O"], "products": ["Mg(OH)2", "NH4Cl"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页172 MgCl2
    {"reactants": ["Mg(OH)2"], "products": ["Mg^2+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页174 Mg(OH)2
    {"reactants": ["Mg(OH)2", "NH4^+"], "products": ["Mg^2+", "NH3·H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页174 Mg(OH)2
    {"reactants": ["Mg(OH)2", "NH4Cl"], "products": ["MgCl2", "NH3", "H2O"],
     "conditions": "加热",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页174 Mg(OH)2
    {"reactants": ["NH3·H2O", "Cu^2+"], "products": ["Cu(OH)2", "NH4^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页178 
    {"reactants": ["NH3·H2O", "SO2"], "products": ["NH4^+", "SO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页178 
    {"reactants": ["SO2", "(NH4)2SO3", "H2O"], "products": ["NH4HSO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页178 
    {"reactants": ["SO2", "NH3·H2O"], "products": ["NH4HSO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页178 
    {"reactants": ["NH3·H2O", "SO3"], "products": ["(NH4)2SO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页178 
    {"reactants": ["(NH4)2CO3"], "products": ["NH4^+", "CO3^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页180 (NH4)2CO3
    {"reactants": ["(NH4)2CO3", "NaOH"], "products": ["NH3", "H2O", "Na2CO3"],
     "conditions": "",
     "gas": [False, False, True, False, False], "precip": [False, False, False, False, False]},   # 书页180 (NH4)2CO3
    {"reactants": ["NH4^+", "HSO3^-", "OH^-"], "products": ["SO3^2-", "NH3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, True, False], "precip": [False, False, False, False, False, False]},   # 书页180 NH4+
    {"reactants": ["OH^-", "NH4^+", "HSO3^-"], "products": ["SO3^2-", "NH3·H2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页180 NH4+
    {"reactants": ["NH4^+", "OH^-"], "products": ["NH3·H2O"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页180 NH4+
    {"reactants": ["NH4^+", "OH^-"], "products": ["NH3", "H2O"],
     "conditions": "",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页180 NH4+
    {"reactants": ["NH4^+", "Zn"], "products": ["Zn^2+", "NH3", "H2"],
     "conditions": "",
     "gas": [False, False, False, True, True], "precip": [False, False, False, False, False]},   # 书页180 NH4+
    {"reactants": ["NH4Al(SO4)2"], "products": ["NH4^+", "Al^3+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页180 NH4Al(SO4)2
    {"reactants": ["NH4Cl"], "products": ["NH4^+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页180 NH4Cl
    {"reactants": ["NH3·H2O", "SO2"], "products": ["(NH4)2SO3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页182 (NH4)2SO3
    {"reactants": ["(NH4)2SO4", "NaOH"], "products": ["NH3", "Na2SO4", "H2O"],
     "conditions": "",
     "gas": [False, False, True, False, False], "precip": [False, False, False, False, False]},   # 书页182 (NH4)2SO4
    {"reactants": ["NH4HCO3", "NaOH"], "products": ["Na2CO3", "NH3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页182 CO2+NH3·H2O
    {"reactants": ["NH4HSO3"], "products": ["NH3", "H2O", "SO2"],
     "conditions": "",
     "gas": [False, True, False, True], "precip": [False, False, False, False]},   # 书页182 NH4HSO3
    {"reactants": ["NH4HSO3", "H2SO4"], "products": ["(NH4)2SO4", "SO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页182 NH4HSO3
    {"reactants": ["NH4HSO4"], "products": ["H^+", "NH4^+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页182 NH4HSO4
    {"reactants": ["NO", "O2", "H2O"], "products": ["HNO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页182 NO
    {"reactants": ["NH4HCO3"], "products": ["NH4^+", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页182 铵盐分解
    {"reactants": ["N2O5", "H2O"], "products": ["HNO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页184 N2O5
    {"reactants": ["NO2"], "products": ["NO", "O2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页184 NO2
    {"reactants": ["CH3CH2OH"], "products": ["CH3CH2O", "H2"],
     "conditions": "",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页184 Na
    {"reactants": ["CH3COOH"], "products": ["CH3COO", "H2"],
     "conditions": "",
     "gas": [False, False, True], "precip": [False, False, False]},   # 书页184 Na
    {"reactants": ["Na", "NH4Cl"], "products": ["NaCl", "NH3", "H2"],
     "conditions": "",
     "gas": [False, False, False, True, True], "precip": [False, False, False, False, False]},   # 书页186 
    {"reactants": ["Na2CO3"], "products": ["Na^+", "CO3^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页186 Na2CO3
    {"reactants": ["Na2CO3", "H2SiO3"], "products": ["Na2SiO3", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页186 Na2CO3
    {"reactants": ["Na^+", "CaR2"], "products": ["NaR", "Ca^2+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页186 常见元素的焰色反应
    {"reactants": ["NaCl"], "products": ["Na^+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页188 NaCl
    {"reactants": ["NaClO"], "products": ["Na^+", "ClO^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页188 NaClO
    {"reactants": ["NaF"], "products": ["Na^+", "F^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页188 NaF
    {"reactants": ["NaHCO3"], "products": ["Na^+", "HCO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页188 NaHCO3
    {"reactants": ["Na2HPO4"], "products": ["Na^+", "HPO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页190 Na2HPO4
    {"reactants": ["NaH2PO4"], "products": ["Na^+", "H2PO4^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页190 NaH2PO4
    {"reactants": ["NaH2PO4", "NaOH"], "products": ["Na3PO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页190 NaH2PO4
    {"reactants": ["NaHS"], "products": ["Na^+", "HS^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页190 NaHS
    {"reactants": ["NaHSO3"], "products": ["Na2SO3", "SO2", "H2O"],
     "conditions": "",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页190 NaHSO3
    {"reactants": ["NaHSO4"], "products": ["Na^+", "H^+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页190 NaHSO4
    {"reactants": ["NaHSO4"], "products": ["Na^+", "HSO4^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页190 NaHSO4
    {"reactants": ["Na2O", "O2"], "products": ["Na2O2"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页192 Na2O
    {"reactants": ["Na2O", "SO2"], "products": ["Na2SO3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页192 Na2O
    {"reactants": ["Na2O2", "H2O"], "products": ["NaOH", "H2O2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页192 Na2O2
    {"reactants": ["Na2O2", "H2SO4"], "products": ["Na2SO4", "O2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, False, False, False]},   # 书页192 Na2O2
    {"reactants": ["Na2O2", "SO2"], "products": ["Na2SO3", "O2"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页192 Na2O2
    {"reactants": ["NaOH"], "products": ["Na^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页192 NaOH
    {"reactants": ["Na2S", "HCl"], "products": ["H2S", "NaCl"],
     "conditions": "",
     "gas": [False, False, True, False], "precip": [False, False, False, False]},   # 书页196 Na2S
    {"reactants": ["NaHS", "H2O"], "products": ["H2S", "NaOH"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页196 Na2S
    {"reactants": ["Na2SO4"], "products": ["Na^+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页196 Na2SO4
    {"reactants": ["O2", "CH2=CH2"], "products": ["CO2", "H2O"],
     "conditions": "点燃",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页200 
    {"reactants": ["O2", "CH2=CH2"], "products": ["CH3CHO"],
     "conditions": "催化剂,加热加压",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页200 
    {"reactants": ["O2", "C6H6O"], "products": ["CO2", "H2O"],
     "conditions": "点燃",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页200 
    {"reactants": ["O2", "H2S"], "products": ["H2O", "SO2"],
     "conditions": "点燃",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页200 
    {"reactants": ["KI", "O3", "H2O"], "products": ["KOH", "I2", "O2"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页202 O3
    {"reactants": ["OH^-", "Ag^+"], "products": ["Ag2O", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, True, False]},   # 书页202 OH^-
    {"reactants": ["OH^-", "CH3CH2-X"], "products": ["CH3CH2-OH", "X^-"],
     "conditions": "加热",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页202 OH^-
    {"reactants": ["OH^-", "H2S"], "products": ["HS^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页204 
    {"reactants": ["OH^-", "SO2"], "products": ["SO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页204 
    {"reactants": ["OH^-", "SiO2"], "products": ["SiO3^2-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页204 
    {"reactants": ["P", "O2"], "products": ["P2O3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页204 P
    {"reactants": ["P2O5", "H2O"], "products": ["HPO3"],
     "conditions": "冷",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页204 P2O5
    {"reactants": ["P4", "O2"], "products": ["P2O3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页204 P4
    {"reactants": ["P4O10", "H2O"], "products": ["HPO3"],
     "conditions": "冷",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页206 P4O10
    {"reactants": ["P4O10", "H2O"], "products": ["H3PO4"],
     "conditions": "加热",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页206 P4O10
    {"reactants": ["PO4^3-", "H^+"], "products": ["H3PO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页206 PO4^3-
    {"reactants": ["Pb", "PbO2", "H^+", "SO4^2-"], "products": ["PbSO4", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页206 Pb
    {"reactants": ["Pb", "SO4^2-"], "products": ["e^-", "PbSO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页206 PbO2
    {"reactants": ["PbSO4", "H2O"], "products": ["e^-", "PbO2", "H^+", "SO4^2-"],
     "conditions": "",
     "gas": [False, False, False, False, False, False], "precip": [False, False, False, False, False, False]},   # 书页206 PbO2
    {"reactants": ["Pb^2+", "S^2-"], "products": ["PbS"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页206 Pb^2+
    {"reactants": ["SO2", "NH3", "H2O"], "products": ["NH4HSO3"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页208 SO2
    {"reactants": ["SO2", "S^2-", "H^+"], "products": ["S", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, True, False]},   # 书页210 
    {"reactants": ["SiO2", "C"], "products": ["Si", "CO2"],
     "conditions": "高温",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页212 SiO2
    {"reactants": ["SiO2", "C"], "products": ["SiC", "CO"],
     "conditions": "高温",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页212 SiO2
    {"reactants": ["X2", "H2S"], "products": ["HX", "S"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, True]},   # 书页214 X2
    {"reactants": ["Zn"], "products": ["e^-", "Zn^2+"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页216 Zn
    {"reactants": ["ZnCl2"], "products": ["Zn^2+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页216 ZnCl2
    {"reactants": ["Zn(OH)2", "H^+"], "products": ["Zn^2+", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页218 
    {"reactants": ["ZnS", "H2SO4"], "products": ["ZnSO4", "H2S"],
     "conditions": "",
     "gas": [False, False, False, True], "precip": [False, False, False, False]},   # 书页218 
    {"reactants": ["CH4", "O2"], "products": ["CO", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页230 
    {"reactants": ["AgCl", "NH3·H2O"], "products": ["[Ag(NH3)2]^+", "Cl^-", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页232 
    {"reactants": ["Fe^3+", "[Fe(CN)6]^4-"], "products": ["Fe4[Fe(CN)6]3"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页232 
    {"reactants": ["Fe^3+", "C6H5OH"], "products": ["[Fe(C6H5O)6]^3-", "H^+"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页232 
    {"reactants": ["Pb^2+", "CrO4^2-"], "products": ["PbCrO4"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, True]},   # 书页234 
    {"reactants": ["Mg^2+", "HCO3^-"], "products": ["MgCO3", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, False, True, False], "precip": [False, False, True, False, False]},   # 书页234 
    {"reactants": ["Ag3PO4", "H^+"], "products": ["Ag^+", "H3PO4"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页234 
    {"reactants": ["CH3CH2OH"], "products": ["CH2=CH2", "H2O"],
     "conditions": "浓硫酸,170℃",
     "gas": [False, True, False], "precip": [False, False, False]},   # 书页240 
    {"reactants": ["H3O^+", "NH2^-"], "products": ["NH3", "H2O"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页246 
    {"reactants": ["SO3^2-", "H2O"], "products": ["HSO3^-", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页248 
    {"reactants": ["HSO3^-", "H2O"], "products": ["H2SO3", "OH^-"],
     "conditions": "",
     "gas": [False, False, False, False], "precip": [False, False, False, False]},   # 书页248 
    {"reactants": ["NH4^+", "AlO2^-", "H2O"], "products": ["NH3", "Al(OH)3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, True]},   # 书页248 
    {"reactants": ["NH4^+", "CN^-", "H2O"], "products": ["NH3·H2O", "HCN"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页248 
    {"reactants": ["NH4^+", "CO3^2-"], "products": ["NH3", "CO2", "H2O"],
     "conditions": "",
     "gas": [False, False, True, True, False], "precip": [False, False, False, False, False]},   # 书页248 
    {"reactants": ["NH4^+", "CO3^2-", "H2O"], "products": ["NH3·H2O", "H2CO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页248 
    {"reactants": ["NH4^+", "F^-", "H2O"], "products": ["NH3·H2O", "HF"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页248 
    {"reactants": ["NH4^+", "HCO3^-", "H2O"], "products": ["NH3·H2O", "H2CO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页248 
    {"reactants": ["NH4^+", "HS^-", "H2O"], "products": ["NH3·H2O", "H2S"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页248 
    {"reactants": ["NH4^+", "HSO3^-", "H2O"], "products": ["NH3·H2O", "H2SO3"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页248 
    {"reactants": ["NH4^+", "S^2-", "H2O"], "products": ["NH3·H2O", "H2S"],
     "conditions": "",
     "gas": [False, False, False, False, False], "precip": [False, False, False, False, False]},   # 书页248 
    {"reactants": ["HBr"], "products": ["H^+", "Br^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["HClO4"], "products": ["H^+", "ClO4^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["HI"], "products": ["H^+", "I^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["HAc"], "products": ["H^+", "Ac^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["H2C2O4"], "products": ["H^+", "HC2O4^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["HC2O4^-"], "products": ["H^+", "C2O4^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["HIO3"], "products": ["H^+", "IO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["LiOH"], "products": ["Li^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["RbOH"], "products": ["Rb^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["CsOH"], "products": ["Cs^+", "OH^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["AgCl"], "products": ["Ag^+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页250 
    {"reactants": ["Na2S"], "products": ["Na^+", "S^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页252 
    {"reactants": ["Na2SO3"], "products": ["Na^+", "SO3^2-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页252 
    {"reactants": ["HgCl2"], "products": ["HgCl^+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页252 
    {"reactants": ["HgCl^+"], "products": ["Hg^2+", "Cl^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页252 
    {"reactants": ["NaHSO3"], "products": ["Na^+", "HSO3^-"],
     "conditions": "",
     "gas": [False, False, False], "precip": [False, False, False]},   # 书页252 
]
