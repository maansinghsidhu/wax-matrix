# WaxMatrix — 黑胶唱片矩阵分级器与死蜡矩阵解码器

**WaxMatrix** 是一款专为发烧友、唱片收藏家和寻宝者设计的离线优先安卓应用程序，用于解码死蜡（deadwax）引出槽矩阵刻印、检查黑胶压片环尺寸、计算专业金矿（Goldmine）品相等级，以及在本地或通过可选云同步管理黑胶唱片收藏。

## 核心功能

1. **离线死蜡矩阵解码器**：即时匹配引出槽刻印压模、压片厂（哥伦比亚特雷霍特、君主、专业、RCA、国会、RTI、QRP、GZ Media）、漆片切割工程师（RL、Porky、RVG、Wally、BG、KPG、TML）及复古压片年代。
2. **唱盘径向表盘与压片环规**：1.00英寸至2.875英寸的交互式光学/触觉黑胶压片环表盘（`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`）。
3. **金矿品相评估实验室**：从近乎全新（NM）到差（P）的确定性分级引擎，具有独立的媒体和封套瑕疵扣除及替换估价。
4. **唱片库与主屏幕小部件**：本地 Room 数据库，用于存储带有保额替换估价的分级黑胶唱片、公式安全的 CSV 导入/导出、纯文本账本导出，以及 Jetpack Glance“正在播放与唱片库价值”主屏幕小部件。
5. **专业版 Gemini 2.5 Flash 微距阅读器**：通过 Firebase AI Logic 的 `gemini-2.5-flash` 提供可选的 AI 驱动微距死蜡引出槽阅读功能，用于引出槽和中心标签的角度闪光照片。
6. **PDF 评估报告与可选多租户云同步**：用于保险和遗产档案的带品牌 PDF 唱片库评估报告，以及与专用 Cloud Firestore 数据库（`wax-matrix`）同步的可选 Google Credential Manager 登录。

## 隐私政策

WaxMatrix 致力于保护用户隐私和离线优先本地存储。
请在 [PRIVACY_POLICY.md](PRIVACY_POLICY.md) 或在线网址 [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix) 阅读我们的完整政策。

## 构建说明

- **SDK**：`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17。
- **构建调试版 APK**：
  ```bash
  ./gradlew assembleDebug
  ```
- **构建发布版 Play AAB**：
  ```bash
  ./gradlew bundleRelease
  ```

## 许可证

本软件根据 Apache 许可证 2.0 版授权。参见 [LICENSE](LICENSE)。版权所有 2026 北田软件有限公司 (Northfield Software LTD)。
