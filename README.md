# 죠죠 스탠드 도감

chap13_new의 Spring Boot와 Gradle 구성을 참고한 CRUD 과제 프로젝트.

1. IntelliJ에서 이 폴더를 Gradle 프로젝트로 연다.
2. Project SDK와 Gradle JVM을 Java 21로 지정한다.
3. Gradle 동기화 후 StandCatalogApplication을 실행한다.
4. http://127.0.0.1:8013/stands 에 접속한다.

첫 실행 시 도감은 비어 있다. 스탠드명, 본체, 등장 부, 능력을 직접 등록한다.
H2 DB 파일은 실행 디렉터리의 data 폴더에 생성된다. 별도 DB 서버는 필요 없다.

시연: 스탠드 등록 → 목록과 상세 확인 → 능력 설명 수정 → 재시작 후 데이터 확인 → 삭제 후 목록 확인.
