# WaxMatrix — 바이닐 매트릭스 그레이더 및 데드왁스 디코더

**WaxMatrix**는 오디오파일, 음반 수집가, 디거들이 런아웃 매트릭스 에칭(데드왁스)을 디코딩하고, 바이닐 프레스 링 치수를 검사하며, 전문적인 골드마인(Goldmine) 상태 등급을 계산하고, 로컬 또는 선택적 클라우드 동기화를 통해 바이닐 컬렉션을 관리할 수 있도록 설계된 오프라인 우선 안드로이드 애플리케이션입니다.

## 주요 기능

1. **오프라인 데드왁스 매트릭스 디코더**: 런아웃 에칭 스탬퍼, 프레스 공장(Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), 래커 커팅 엔지니어(RL, Porky, RVG, Wally, BG, KPG, TML), 빈티지 프레스 시대를 즉시 매칭합니다.
2. **턴테이블 래디얼 다이얼 및 링 게이지**: 1.00인치부터 2.875인치까지 지원하는 대화형 광학/촉각 바이닐 프레스 링 다이얼(`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **골드마인 그레이딩 Lab**: 미디어 및 슬리브 결함 공제와 대체 가치 평가가 포함된 Near-Mint(NM)부터 Poor(P)까지의 결정론적 등급 산정 엔진.
4. **크레이트 볼트 및 홈 화면 위젯**: 보증된 대체 가치 평가와 함께 등급이 매겨진 바이닐 레코드를 저장하는 로컬 Room 데이터베이스, 수식 안전한 CSV 가져오기/내보내기, 일반 텍스트 원장 내보내기, Jetpack Glance "Now Spinning & Crate Value" 홈 화면 위젯.
5. **Pro Gemini 2.5 Flash 매크로 리더**: 런아웃 그루브 및 센터 레이블의 각도 플래시 사진을 위해 Firebase AI Logic을 통한 `gemini-2.5-flash` 기반의 선택적 AI 런아웃 데드왁스 판독 기능.
6. **PDF 감정서 및 선택적 멀티테넌트 클라우드 동기화**: 보험 및 상속 아카이브용 브랜드 PDF 크레이트 감정서, 그리고 전용 Cloud Firestore 데이터베이스(`wax-matrix`)와 동기화되는 Google Credential Manager 선택적 로그인.

## 개인정보 처리방침

WaxMatrix는 사용자의 프라이버시와 오프라인 우선 로컬 스토리지를 최우선으로 생각합니다.
전체 정책은 [PRIVACY_POLICY.md](PRIVACY_POLICY.md) 또는 온라인 [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)에서 확인하세요.

## 빌드 지침

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **디버그 APK 빌드**:
  ```bash
  ./gradlew assembleDebug
  ```
- **릴리스 Play AAB 빌드**:
  ```bash
  ./gradlew bundleRelease
  ```

## 라이선스

Apache License, Version 2.0에 따라 라이선스가 부여됩니다. [LICENSE](LICENSE)를 참조하세요. Copyright 2026 Northfield Software LTD.
