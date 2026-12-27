# WaxMatrix — デッドワックス・マトリクス・デコーダー＆盤質査定ツール

**WaxMatrix** は、オーディオファイルやレコードコレクター、ディガー向けに設計されたオフラインファーストのAndroidアプリです。ランアウト溝（デッドワックス）のマトリクス刻印のデコード、レコードプレスリング寸法の確認、プロ仕様のゴールドマイン（Goldmine）コンディション査定の算出、そしてローカルまたはオプションのクラウド同期によるレコードコレクションの管理を行います。

## 主な機能

1. **オフライン・デッドワックス・マトリクス・デコーダー**: ランアウト刻印のスタンパー、プレス工場（コロンビア・テラホート、モナーク、スペシャリティ、RCA、キャピトル、RTI、QRP、GZ Media）、ラッカーカッティングエンジニア（RL、Porky、RVG、Wally、BG、KPG、TML）、およびヴィンテージプレスの年代を即座に照合します。
2. **ターンテーブル・ラジアルダイヤル＆リングゲージ**: 1.00インチから2.875インチまでのインタラクティブな光学/触覚式バイニールプレスリングダイヤル（`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`）。
3. **ゴールドマイン査定ラボ**: メディアとスリーブの欠陥控除および代替え評価額を備えた、ニアミント（NM）からプール（P）までの決定論的査定エンジン。
4. **クレート・ボールト＆ホームウィジェット**: 保険用評価額付きで査定済みレコードを保存するローカルRoomデータベース、数式安全なCSVインポート/エクスポート、プレーンテキストの台帳エクスポート、およびJetpack Glanceの「Now Spinning & Crate Value」ホーム画面ウィジェット。
5. **Pro Gemini 2.5 Flashマクロリーダー**: ランアウト溝やセンターレーベルの角度付きフラッシュ写真向け、Firebase AI Logic経由の`gemini-2.5-flash`を活用したオプションのAIマクロ・デッドワックス読取機能。
6. **PDF鑑定書＆オプションのマルチテナント・クラウド同期**: 保険や遺産相続用のブランド付きPDF鑑定書、および専用Cloud Firestoreデータベース（`wax-matrix`）と同期するGoogle Credential Managerによるオプションのサインイン。

## プライバシーポリシー

WaxMatrixは、ユーザーのプライバシーとオフラインファーストのローカルストレージを最優先に考えています。
詳細なポリシーは [PRIVACY_POLICY.md](PRIVACY_POLICY.md) またはオンラインの [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix) をご覧ください。

## ビルド手順

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **デバッグAPKのビルド**:
  ```bash
  ./gradlew assembleDebug
  ```
- **リリース用Play AABのビルド**:
  ```bash
  ./gradlew bundleRelease
  ```

## ライセンス

Apache License, Version 2.0 の下でライセンスされています。[LICENSE](LICENSE) をご覧ください。Copyright 2026 Northfield Software LTD.
