# 隐私政策 — WaxMatrix

**生效日期：** 2026年12月27日  
**开发者：** 北田软件有限公司 (Northfield Software LTD) (`Maani Singh`)  
**注册地址：** 英国伯明翰女王头路 89 号 (89 Queens Head Road, Birmingham, UK)  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**在线政策网址：** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. 本地优先离线存储

WaxMatrix 旨在完全离线工作，无需帐户或互联网连接：

- 死蜡矩阵解析、压片环匹配、金矿瑕疵分级和唱片库估价均在您的设备上本地运行。
- 保存的黑胶唱片和用户首选项（如 Material You 动态颜色）使用 Android Room 和 Jetpack DataStore 本地存储在您的设备上。
- WaxMatrix 不包含**任何第三方广告 SDK** 且**没有任何行为分析追踪器**。

## 2. 相机与照片访问（可选）

- **相机权限 (`android.permission.CAMERA`)**：仅当您在金矿品相评估实验室中点击**捕获照片**以拍摄黑胶引出槽或中心标签时才会请求。
- **照片选择器**：使用安卓隐私保护照片选择器，确保 WaxMatrix 仅能访问您选择的特定图像。
- 除非您明确启动**专业版 Gemini 2.5 Flash AI 扫描**，否则选定的图像将保留在您的设备上。

## 3. 可选 AI 死蜡微距阅读器（专业功能）

- 当您订阅了 **WaxMatrix Pro** 并手动点击**分析死蜡照片**时，您选择的照片和可选的备忘录提示将通过 TLS 经由 Firebase AI Logic 发送到谷歌的 `gemini-2.5-flash` 模型，专门用于提取死蜡矩阵字符串、压片厂详情和环规提示。
- 如果您处于离线状态或未准备照片，WaxMatrix 将退回到设备上的预览解码器，而不传输任何数据。

## 4. 可选云同步与身份验证

- 您可以选择通过 Android Credential Manager（Identity Platform 租户 `wax-matrix-cxeg5`）使用您的谷歌帐户登录，并将您的唱片库备份到我们专用的 Cloud Firestore 数据库（`wax-matrix`）。
- 云同步数据严格限于 `wax-matrix` 租户和数据库内您经身份验证的用户 ID (`uid`)。
- 您可以随时从设置中注销，或通过联系 `maanindersinghsidhu@gmail.com` 请求删除您在云端同步的记录。

## 5. 谷歌应用商店计费

- 应用内订阅（`wax_pro_monthly` 改为 `waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`）和终身通行证（`waxmatrix_pro_lifetime`）由**谷歌应用商店计费**安全处理。WaxMatrix 不收集或存储支付卡号或账单地址。

## 6. 儿童隐私与联系方式

- WaxMatrix 适用于一般受众和收藏家，不会故意收集 13 岁以下（或您司法管辖区适用的年龄）儿童的个人信息。

如有关于隐私的问题、数据删除请求或支持，请联系：  
**北田软件有限公司 (Northfield Software LTD)**  
英国伯明翰女王头路 89 号 (89 Queens Head Road, Birmingham, UK)  
邮箱：`maanindersinghsidhu@gmail.com`
