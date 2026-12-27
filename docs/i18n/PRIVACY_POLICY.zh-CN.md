# 隐私政策 — QuarterSet

**生效日期:** 2026年12月27日  
**开发者:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**联系邮箱:** `maanindersinghsidhu@gmail.com`  
**网页链接:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quarter-set`

## 1. 本地优先的数据所有权
QuarterSet 使用 Android Room 和 DataStore 将您的 1099 收入条目、附表 C 抵扣、家庭办公室面积设置和里程表行程日志本地存储在您的设备上。核心税务计算和 CSV 导出 100% 离线运行，无需创建账户，也没有任何广告追踪器。

## 2. 零敏感权限
QuarterSet **不请求任何后台定位、相机、联系人或存储权限**。当您选择收据照片进行 Pro AI 分类时，QuarterSet 使用 Android 系统相片选择器（`PickVisualMedia`），因此只会读取您明确选择的那张照片。

## 3. 可选云备份与 AI 分类（QuarterSet Pro）
- **可选 Google Sign-In 与 Cloud Firestore 同步**：如果您在设置中选择加入，您的账目记录将存储在我们受租户保护的 Firebase 项目（`fleet-03-maani`）中的独立用户路径（`/users/{uid}/...`）下。您可以随时登出、导出或删除您的数据。
- **Gemini 2.5 Flash 收据分类器**：只有您明确提交用于分类的收据文本或图片才会发送至 Firebase AI Logic。
- **Google Play 计费**：订阅和终身买断购买由 Google Play 安全处理。

## 4. 数据保留与删除
当您删除条目或卸载应用时，本地记录将被清除。如需请求删除可选的云备份记录，请发送电子邮件至 `maanindersinghsidhu@gmail.com` 或访问我们的账户删除页面。
