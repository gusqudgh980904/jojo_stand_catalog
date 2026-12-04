# Spring Boot 기반 죠죠 스탠드 도감

## 개발 목적
스탠드, 본체, 등장 부, 능력을 저장하고 목록·상세 조회 및 수정·삭제를 제공한다.

## 구성
Java 21, Gradle, Spring Boot, Spring Data JPA, Thymeleaf, H2.
StandController가 화면의 요청을 받아 StandRepository를 호출한다. Stand 엔티티는 stands 테이블에 매핑된다. 조회된 정보는 Thymeleaf 화면에 표시한다.

| 컬럼 | 자료형 | 의미 |
|---|---|---|
| id | BIGINT | 자동 생성 기본 키 |
| name | VARCHAR(80) | 스탠드 이름 |
| stand_user | VARCHAR(80) | 본체 이름 |
| story_part | INTEGER | 등장 부 |
| ability | VARCHAR(2000) | 능력 설명 |

| 기능 | 요청 | 처리 |
|---|---|---|
| 등록 | POST /stands | 입력 검증 후 새 항목 저장 |
| 조회 | GET /stands, GET /stands/{id} | 목록과 상세 조회 |
| 수정 | POST /stands/{id}/edit | 기존 항목에 변경 내용 저장 |
| 삭제 | POST /stands/{id}/delete | 기존 항목 삭제 |

## 실행 결과
직접 실행한 뒤 등록 폼, 등록 후 상세, 수정 후 상세, 삭제 후 목록을 캡처해 첨부한다. 각 이미지 아래에 실제 입력값과 동작 결과를 한 줄씩 적는다.
