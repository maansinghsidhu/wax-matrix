# 개인정보 처리방침 — WaxMatrix

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (`Maani Singh`)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**온라인 정책 URL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. 로컬 우선 오프라인 스토리지

WaxMatrix는 계정이나 인터넷 연결 없이 완전히 오프라인으로 작동하도록 설계되었습니다:

- 데드왁스 매트릭스 파싱, 프레스 링 매칭, 골드마인 결함 그레이딩, 크레이트 평가가 기기에서 로컬로 실행됩니다.
- 저장된 바이닐 레코드와 사용자 설정(Material You 동적 색상 등)은 Android Room 및 Jetpack DataStore를 사용하여 기기에 로컬로 저장됩니다.
- WaxMatrix에는 **타사 광고 SDK** 및 **행동 분석 추적기**가 포함되어 있지 않습니다.

## 2. 카메라 및 사진 접근 (선택 사항)

- **카메라 권한 (`android.permission.CAMERA`)**: 골드마인 그레이딩 Lab에서 바이닐 런아웃 그루브나 센터 레이블을 촬영하기 위해 **사진 캡처**를 탭할 때만 요청됩니다.
- **사진 선택기**: Android의 개인정보 보호 사진 선택기를 사용하여 WaxMatrix가 사용자가 선택한 특정 이미지에만 접근할 수 있도록 합니다.
- 선택한 이미지는 사용자가 명시적으로 **Pro Gemini 2.5 Flash AI 스캔**을 시작하지 않는 한 기기에 유지됩니다.

## 3. 선택적 AI 데드왁스 매크로 리더 (Pro 기능)

- **WaxMatrix Pro** 구독자가 수동으로 **데드왁스 사진 분석**을 탭하면, 선택한 사진과 선택적 메모장 힌트가 Firebase AI Logic을 통해 Google의 `gemini-2.5-flash` 모델로 TLS를 통해 전송되어 데드왁스 매트릭스 문자열, 프레스 공장 세부 정보, 링 게이지 힌트만을 추출합니다.
- 오프라인 상태이거나 사진을 준비하지 않은 경우, WaxMatrix는 데이터 전송 없이 기기 내 미리보기 디코더로 대체됩니다.

## 4. 선택적 클라우드 동기화 및 인증

- Android Credential Manager(Identity Platform 테넌트 `wax-matrix-cxeg5`)를 통해 Google 계정으로 선택적으로 로그인하고, Crate Vault를 전용 Cloud Firestore 데이터베이스(`wax-matrix`)에 백업할 수 있습니다.
- 클라우드 동기화 데이터는 `wax-matrix` 테넌트 및 데이터베이스 내의 인증된 사용자 ID(`uid`)에만 엄격하게 한정됩니다.
- 설정에서 언제든지 로그아웃하거나 `maanindersinghsidhu@gmail.com`으로 연락하여 클라우드에 동기화된 레코드의 삭제를 요청할 수 있습니다.

## 5. Google Play 결제

- 인앱 구독(`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`) 및 평생 패스(`waxmatrix_pro_lifetime`)는 **Google Play 결제**를 통해 안전하게 처리됩니다. WaxMatrix는 결제 카드 번호나 청구지 주소를 수집하거나 저장하지 않습니다.

## 6. 아동의 개인정보 보호 및 연락처

- WaxMatrix는 일반 대중과 수집가를 대상으로 하며, 13세 미만(또는 관할 구역의 해당 연령) 아동의 개인 정보를 고의로 수집하지 않습니다.

개인정보 보호 관련 질문, 데이터 삭제 요청 또는 지원이 필요한 경우 연락주세요:  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, UK  
이메일: `maanindersinghsidhu@gmail.com`
