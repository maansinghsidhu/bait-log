# 개인정보 처리방침 — BaitLog (`com.northfield.baitlog`)

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**온라인 방침:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log

## 1. 오프라인 우선 및 로컬 데이터 저장
BaitLog는 서비스 현장, 미끼 스테이션 핀 좌표, 차단 마커, EPA 살포 기록, 화학 약품 재고, 시공자 면허 프로필을 Android Room과 DataStore를 사용하여 **사용자 기기에 로컬로 저장**합니다. 핵심 탱크 혼합 계산, 외곽 매핑, CSV/JSON 내보내기, PDF 규정 준수 보고서는 계정 없이 100% 오프라인으로 작동합니다.

## 2. 선택적 Google 로그인 및 클라우드 동기화 (Pro)
기기 간 기록을 동기화하기 위해 설정에서 Google 로그인을 선택하면, BaitLog는 Google Credential Manager 및 격리된 Firebase 인증 테넌트(`bait-log-k8j5g`)를 통해 인증합니다. 현장 속성과 EPA 살포 기록은 인증된 사용자 ID(`/users/{uid}/...`) 하에 Cloud Firestore(`bait-log`)에 엄격하게 저장됩니다. 언제든지 로그아웃하고 BaitLog를 로컬에서 계속 사용할 수 있습니다.

## 3. 카메라 및 AI 라벨 스캐너 (Pro)
BaitLog는 AI EPA 라벨 및 해충 흔적 스캐너에서 [사진 촬영]을 누를 때만 `android.permission.CAMERA` 권한을 요청합니다. 촬영되었거나 갤러리에서 선택한 사진은 EPA 등록 번호, 유효성분, 희석비, 구조화된 시공 메모를 추출하기 위해 Google Firebase AI Logic(`gemini-2.5-flash`)으로 전송되며 광고 목적으로 사용되지 않습니다.

## 4. 결제 (Google Play Billing)
선택적 BaitLog Pro 구독(`$5.99/월`, `$39.99/년`) 및 평생 소장(`$69.99`)은 Google Play Billing을 통해서만 독점 처리됩니다. Northfield Software LTD는 결제 카드 정보를 수신하거나 저장하지 않습니다.

## 5. 데이터 삭제 및 연락처
클라우드에 동기화된 기록의 삭제를 요청하거나 개인정보 관련 문의가 있으신 경우 **maanindersinghsidhu@gmail.com**으로 이메일을 보내주세요.
