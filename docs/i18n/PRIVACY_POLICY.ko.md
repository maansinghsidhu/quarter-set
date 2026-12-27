# 개인정보 처리방침 — QuarterSet

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**연락처:** `maanindersinghsidhu@gmail.com`  
**웹 URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quarter-set`

## 1. 로컬 우선 데이터 소유권
QuarterSet은 Android Room 및 DataStore를 사용하여 1099 수입 항목, 스케줄 C 공제, 홈오피스 면적 설정, 오도미터 주행 거리 로그를 기기에 로컬로 저장합니다. 핵심 세금 계산 및 CSV 내보내기는 계정 생성 및 광고 추적기 없이 100% 오프라인으로 작동합니다.

## 2. 민감한 권한 없음
QuarterSet은 **백그라운드 위치, 카메라, 연락처, 저장소 권한을 요구하지 않습니다**. Pro AI 분류를 위해 영수증 사진을 선택할 때, QuarterSet은 Android 시스템 포토 피커(`PickVisualMedia`)를 사용하므로 사용자가 선택한 사진만 읽어들입니다.

## 3. 선택적 클라우드 백업 및 AI 분류 (QuarterSet Pro)
- **선택적 Google 로그인 및 Cloud Firestore 동기화**: 설정에서 동의한 경우, 원장 기록은 당사의 테넌트 잠금 Firebase 프로젝트(`fleet-03-maani`) 내의 격리된 사용자 경로(`/users/{uid}/...`)에 저장됩니다. 언제든지 로그아웃하거나 데이터를 내보내고 삭제할 수 있습니다.
- **Gemini 2.5 Flash 영수증 분류기**: 분류를 위해 명시적으로 제출한 영수증 텍스트 또는 이미지만 Firebase AI Logic으로 전송됩니다.
- **Google Play Billing**: 구독 및 평생 구매는 Google Play를 통해 안전하게 처리됩니다.

## 4. 데이터 보관 및 삭제
항목을 삭제하거나 앱을 제거하면 로컬 기록이 삭제됩니다. 선택적 클라우드 백업 기록 삭제를 요청하려면 `maanindersinghsidhu@gmail.com`으로 이메일을 보내거나 계정 삭제 페이지를 방문하세요.
