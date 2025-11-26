# SchooLend - 학교 물품 대여 시스템

학교 내 공용 장비(카메라, 노트북, 삼각대 등)의 예약 및 대여를 관리하는 REST API 서버입니다.

## 기술 스택

- **Language**: Java 21
- **Framework**: Spring Boot 4.0.0
- **ORM**: Spring Data JPA
- **Database**: MySQL 8.0
- **Security**: Spring Security
- **Build Tool**: Gradle
- **Documentation**: SpringDoc OpenAPI (Swagger)
- **Mapping**: MapStruct
- **SQL Logging**: P6Spy

## 주요 기능

### 1. 회원 관리 (Member)
- 회원 가입/조회/수정/탈퇴
- 학번 중복 검증
- 비밀번호 암호화 (BCrypt)

### 2. 장비 관리 (Equipment)
- 장비 등록/조회/수정/삭제
- 장비 상태 관리 (AVAILABLE, RENTED, MAINTENANCE)
- 카테고리별 분류 (CAMERA, LAPTOP, TRIPOD, AUDIO, ETC)
- 대여 가능 장비 검색

### 3. 대여 관리 (Rental)
- 대여 예약/수령/반납/취소
- **기간 중복 검증** (JPQL 기반)
- 연체 관리 및 자동 감지
- 장비 상태 자동 변경

## 핵심 비즈니스 로직

### 기간 중복 체크 (JPQL)
```java
@Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
       "FROM Rental r " +
       "WHERE r.equipment.id = :equipmentId " +
       "AND r.rentalStatus IN ('RESERVED', 'RENTED') " +
       "AND r.startDate <= :endDate " +
       "AND r.endDate >= :startDate")
boolean existsRentalConflict(Long equipmentId, LocalDate startDate, LocalDate endDate);
```

### 장비 상태 자동 변경
| 이벤트 | Equipment 상태 | Rental 상태 |
|--------|---------------|-------------|
| 예약 생성 | AVAILABLE → RENTED | → RESERVED |
| 장비 수령 | 유지 | RESERVED → RENTED |
| 장비 반납 | RENTED → AVAILABLE | RENTED → RETURNED |
| 예약 취소 | RENTED → AVAILABLE | 삭제 |

## 시작하기

### 사전 요구사항
- Java 21
- MySQL 8.0
- Gradle 9.x

### 데이터베이스 설정
```sql
CREATE DATABASE schoolend CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### application.yml 수정
```yaml
spring:
  datasource:
    url: jdbc:p6spy:mysql://localhost:3306/schoolend?serverTimezone=Asia/Seoul
    username: your_username
    password: your_password
```

### 실행
```bash
# 빌드
./gradlew clean build

# 실행
./gradlew bootRun

# 또는 jar 파일 실행
java -jar build/libs/SchooLendServer-0.0.1-SNAPSHOT.jar
```

## API 문서

애플리케이션 실행 후 Swagger UI로 API 명세를 확인할 수 있습니다:

**Swagger UI**: http://localhost:8080/swagger-ui/index.html

## API 엔드포인트

### 회원 (Member)
- `POST /api/members` - 회원 가입
- `GET /api/members` - 회원 목록 조회
- `GET /api/members/{id}` - 회원 상세 조회
- `PUT /api/members/{id}` - 회원 정보 수정
- `DELETE /api/members/{id}` - 회원 탈퇴

### 장비 (Equipment)
- `POST /api/equipments` - 장비 등록
- `GET /api/equipments` - 장비 목록 조회
- `GET /api/equipments/{id}` - 장비 상세 조회
- `PUT /api/equipments/{id}` - 장비 정보 수정
- `DELETE /api/equipments/{id}` - 장비 삭제
- `GET /api/equipments/available` - 대여 가능 장비 검색
- `PATCH /api/equipments/{id}/status` - 장비 상태 변경

### 대여 (Rental)
- `POST /api/rentals` - 대여 예약
- `GET /api/rentals` - 대여 목록 조회
- `GET /api/rentals/{id}` - 대여 상세 조회
- `PATCH /api/rentals/{id}/pickup` - 장비 수령 처리
- `PATCH /api/rentals/{id}/return` - 장비 반납 처리
- `DELETE /api/rentals/{id}` - 예약 취소
- `GET /api/rentals/members/{memberId}` - 내 대여 내역 조회
- `GET /api/rentals/overdue` - 연체 목록 조회

## 패키지 구조
```
src/main/java/com/example/schoolendserver/
├── global/
│   ├── common/          # BaseTimeEntity, ApiResponse
│   ├── config/          # Swagger, Security, JPA 설정
│   └── exception/       # 전역 예외 처리
├── member/              # 회원 도메인
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   └── mapper/
├── equipment/           # 장비 도메인
│   └── ...
└── rental/              # 대여 도메인
    └── ...
```

## 에러 코드
| 코드 | HTTP | 설명 |
|------|------|------|
| M001 | 404 | 회원을 찾을 수 없음 |
| M002 | 409 | 이미 등록된 학번 |
| E001 | 404 | 장비를 찾을 수 없음 |
| E002 | 409 | 대여 불가능한 장비 |
| R001 | 404 | 대여 정보를 찾을 수 없음 |
| R002 | 409 | 대여 기간 중복 |
| R003 | 400 | 잘못된 대여 기간 |
| R004 | 400 | 이미 반납된 장비 |

## 개발 도구

### P6Spy SQL 로깅
개발 환경에서 실제 실행되는 SQL과 바인딩 파라미터를 콘솔에서 확인할 수 있습니다.

### MapStruct
Entity ↔ DTO 변환 코드가 컴파일 타임에 자동 생성되어 성능과 안정성을 보장합니다.

## 테스트
```bash
# 전체 테스트 실행
./gradlew test

# 특정 테스트 실행
./gradlew test --tests MemberServiceTest
```

## 라이선스
이 프로젝트는 교육 목적으로 만들어졌습니다.
