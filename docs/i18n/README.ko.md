# BaitLog (`com.northfield.baitlog`) — 한국어 가이드

**오프라인 EPA 탱크 혼합비 희석 계산기, 대화형 외곽 미끼 스테이션 지도, 해충 방제 기술자를 위한 현장 규정 준수 일지.**

## 주요 기능
- **오프라인 EPA 희석 엔진**: 1 gal B&G, 4 gal 백팩, 50/100 gal 트럭 파워 장비 및 선형 피트 흰개미 트렌치(`4 gal / 10 linear ft`)를 지원하며, `fl oz / 1,000 sq ft`, `fl oz / gal`, `완성 AI %`를 자동 EPA 최소/최대 라벨 가이드라인과 함께 계산합니다.
- **공간 줌/팬 현장 외곽 캔버스**: 설치류 미끼 스테이션 핀(`S-01`, `S-02`...)을 배치하고, 상태(`손상 없음`, `부분 섭식`, `비어 있음`, `파손됨`)를 원터치로 변경하며, 침입구 마커(`E-01`)를 놓고 외벽을 그립니다.
- **규정 준수 일지 및 안전한 내보내기**: EPA 등록 번호, 로트/배치 번호, 대상 해충, 시공 방법을 기록합니다. 포맷 안전한 CSV, 텍스트 기반 현장 지도, JSON 백업을 오프라인에서 내보냅니다.
- **동적 앱 단축키 &amp; Glance 위젯**: 흰개미 트렌치, 외곽 비펜트린, 실내 겔 프리셋으로 곧바로 실행하고 홈 화면에서 스테이션 개수를 확인하세요.
- **BaitLog Pro (Google Play Billing v8)**: Gemini 2.5 Flash EPA 약통 라벨 OCR, 면허 번호 &amp; 서명란이 포함된 주 규정 준수 PDF 보고서, 상업용 섭식 히트맵, 화학 약품 재고 부족 알림, 선택적 Firebase 클라우드 동기화를 잠금 해제합니다.

## 기술 스택
- Kotlin, Jetpack Compose, Material 3 (`Archivo` + `Roboto Mono` `tnum`), Room (`exportSchema = true`), DataStore, Glance AppWidget, Google Play Billing v8 (`8.0.0`), Firebase AI Logic (`gemini-2.5-flash`), Identity Platform 테넌트 인증 + Cloud Firestore.

## 라이선스 및 개인정보 처리방침
- [MIT 라이선스](LICENSE)
- [개인정보 처리방침](PRIVACY_POLICY.md)
