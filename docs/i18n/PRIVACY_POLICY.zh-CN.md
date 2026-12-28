# 隐私政策 — BaitLog (`com.northfield.baitlog`)

**生效日期：** 2026年12月28日  
**开发者：** Northfield Software LTD (Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**在线政策：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log

## 1. 离线优先与本地数据存储
BaitLog 使用 Android Room 和 DataStore 将您的服务站点、诱饵站图钉坐标、封堵标记、EPA 喷洒记录、化学品库存以及施药员执照档案**严格存储在您的本地设备上**。核心混配计算、外围绘图、CSV/JSON 导出以及 PDF 合规报告均可在无账号情况下 100% 离线运行。

## 2. 可选 Google 登录与云端同步 (Pro)
如果您选择在设置中通过 Google 登录以在多台设备间同步记录，BaitLog 将通过 Google Credential Manager 和隔离的 Firebase 认证租户（`bait-log-k8j5g`）进行身份验证。您的站点属性和 EPA 喷洒记录将严格存储在您验证过的用户 ID（`/users/{uid}/...`）之下的 Cloud Firestore（`bait-log`）中。您可以随时退出登录并继续在本地使用 BaitLog。

## 3. 相机与 AI 标签扫描仪 (Pro)
BaitLog 仅在您点击 AI EPA 标签与虫害证据扫描仪中的 [拍照] 时才会请求 `android.permission.CAMERA` 权限。拍摄或从相册选择的照片仅会发送至 Google Firebase AI Logic（`gemini-2.5-flash`）以提取 EPA 登记号、有效成分、稀释率及结构化施药备注，绝不会用于广告目的。

## 4. 支付 (Google Play Billing)
可选的 BaitLog Pro 订阅（`$5.99/月`、`$39.99/年`）及买断（`$69.99`）均由 Google Play Billing 独家处理。Northfield Software LTD 绝不会接收或存储您的支付卡信息。

## 5. 数据删除与联系方式
如需请求删除云端同步的记录或咨询隐私相关问题，请发送电子邮件至 **maanindersinghsidhu@gmail.com**。
