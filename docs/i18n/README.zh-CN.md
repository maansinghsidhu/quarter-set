# QuarterSet — 1099 季度税收与抵扣账本 (Simplified Chinese / 简体中文)

QuarterSet (`com.northfield.quarterset`) 是一款专为 1099 独立承包人、自由职业者和个人企业主打造的离线优先 Android 工作台。使用 Kotlin、Jetpack Compose、Material 3、Room 和 Jetpack Glance 构建，无需强制登录墙或后台 GPS 耗电，即可计算 IRS 附表 C 净利润、15.3% 自雇税、20% QBI 抵扣、100%/110% 去年安全港季度分期预缴、家庭办公室面积比例以及零耗电量的里程表差值行程日志。

## 核心功能

- **免费离线工作台**：
  - 季度安全港税收存钱罐可视化图表（`Canvas`）与 Form 1040-ES 截止日期倒计时
  - 附表 C 净利润、15.3% 自雇税（92.35% 基数 + 半自雇税调整）、20% QBI 抵扣及联邦/州税收预测
  - 互动式家庭办公室平面图比例滑块，实时对比 IRS 简化法（每平方英尺 5 美元，最高 1,500 美元）与实际费用占比
  - 无限制里程表差值行程日志、附表 C 与里程规范化 CSV 及 JSON 备份导出
  - 用于一键记录行程的 Glance 桌面小组件与应用快捷方式
- **QuarterSet Pro（Google Play 计费 v8）**：
  - Gemini 2.5 Flash 1099-NEC 与收据照片附表 C 智能分类器
  - 专业级 CPA 认证 PDF 税务包导出
  - 可选的租户隔离 Google 登录与 Cloud Firestore 多设备云端备份
  - 多年度 YoY 实际税率与季度差异分析

## 隐私与支持

- 隐私政策: [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)
- 开发者: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
