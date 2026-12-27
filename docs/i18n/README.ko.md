# QuarterSet — 1099 분기별 세금 및 공제 원장 (Korean / 한국어)

QuarterSet(`com.northfield.quarterset`)은 1099 계약자, 프리랜서, 1인 사업자를 위한 오프라인 우선 안드로이드 워크벤치입니다. Kotlin, Jetpack Compose, Material 3, Room, Jetpack Glance로 구축되었으며, 강제 로그인 벽이나 백그라운드 GPS 배터리 소모 없이 IRS 스케줄 C 순이익, 15.3% 자영업세, 20% QBI 공제, 100%/110% 전년도 세이프하버 분기별 납부액, 홈오피스 평면도 비율, 배터리 소모 없는 오도미터 차이 주행 거리 로그를 계산합니다.

## 핵심 기능

- **무료 오프라인 워크벤치**:
  - 분기별 세이프하버 세금 버킷 시각화 도구(`Canvas`) 및 Form 1040-ES 마감일 카운트다운
  - 스케줄 C 순이익, 15.3% SE 세금(92.35% 베이스 + 반액 SE 조정), 20% QBI 공제 및 연방/주 세금 예측
  - IRS 간이 방식(sq ft당 5달러, 최대 1,500달러)과 실제 비용 %를 비교하는 인터랙티브 홈오피스 평면도 비율 슬라이더
  - 무제한 오도미터 차이 주행 거리 로그 및 스프레드시트/CPA 제출용 CSV 및 JSON 백업
  - 1-탭 주행 기록을 위한 글랜스 홈 화면 위젯 및 앱 바로가기
- **QuarterSet Pro (Google Play 결제 v8)**:
  - Gemini 2.5 Flash 1099-NEC 및 영수증 사진 스케줄 C 분류기
  - CPA 제출용 브랜드 PDF 세무 패킷 내보내기
  - 선택적 테넌트 격리 Google 로그인 및 Cloud Firestore 다기기 백업
  - 다년도 YoY 유효 세율 및 분기별 변동 분석

## 개인정보 보호 및 지원

- 개인정보 처리방침: [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md)
- 개발자: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
