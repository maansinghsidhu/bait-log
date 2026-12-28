# BaitLog (`com.northfield.baitlog`) — 简体中文指南

**离线 EPA 药箱混配稀释计算器、交互式外围诱饵站地图以及面向虫害防治技术人员的现场合规台账。**

## 功能特点
- **离线 EPA 稀释引擎**：支持 1 加仑 B&G、4 加仑背负式、50/100 加仑车载动力喷雾机及线性英尺白蚁沟槽（`4 gal / 10 linear ft`），自动按 EPA 标签上下限规范计算 `fl oz / 1,000 sq ft`、`fl oz / gal` 及 `成品有效成分 %`。
- **空间平移/缩放站点外围画布**：放置带编号的啮齿动物诱饵站图钉（`S-01`、`S-02`…），一键循环状态（`完好`、`部分取食`、`空站`、`损坏`），放置入侵标记（`E-01`）并绘制外围墙壁。
- **合规台账与安全导出**：记录 EPA 登记号、批次号、目标害虫和施药方法。离线导出符合格式的 CSV 日志、文本站点地图及 JSON 备份。
- **动态应用快捷方式与 Glance 小组件**：直接启动白蚁沟槽、外围联苯菊酯或室内凝胶预设，并在主屏幕查看站点计数。
- **BaitLog Pro (Google Play Billing v8)**：解锁 Gemini 2.5 Flash EPA 药桶标签 OCR、带执照号与签名栏的州合规 PDF 报告、商业消耗热力图、化学品库存预警及可选的 Firebase 云端同步。

## 技术栈
- Kotlin, Jetpack Compose, Material 3 (`Archivo` + `Roboto Mono` `tnum`), Room (`exportSchema = true`), DataStore, Glance AppWidget, Google Play Billing v8 (`8.0.0`), Firebase AI Logic (`gemini-2.5-flash`), Identity Platform 租户认证 + Cloud Firestore。

## 许可证与隐私
- [MIT 许可证](LICENSE)
- [隐私政策](PRIVACY_POLICY.md)
