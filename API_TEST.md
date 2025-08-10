# Member API 테스트 가이드

## 애플리케이션 실행
```bash
./gradlew bootRun
```

또는 IDE에서 `Demo1Application` 클래스를 직접 실행

## API 엔드포인트

### 1. 회원 생성 (POST)
```bash
curl -X POST http://localhost:8080/api/members \
  -H "Content-Type: application/json" \
  -d '{
    "name": "홍길동",
    "email": "hong@example.com",
    "age": 25
  }'
```

### 2. 모든 회원 조회 (GET)
```bash
curl -X GET http://localhost:8080/api/members
```

### 3. ID로 회원 조회 (GET)
```bash
curl -X GET http://localhost:8080/api/members/1
```

### 4. 이메일로 회원 조회 (GET)
```bash
curl -X GET http://localhost:8080/api/members/email/hong@example.com
```

## H2 Database Console
애플리케이션 실행 후 브라우저에서 접속:
- URL: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:testdb
- User Name: sa
- Password: (공백)

## 예제 데이터 생성 테스트
```bash
# 첫 번째 회원 생성
curl -X POST http://localhost:8080/api/members \
  -H "Content-Type: application/json" \
  -d '{
    "name": "김철수",
    "email": "kim@example.com",
    "age": 30
  }'

# 두 번째 회원 생성
curl -X POST http://localhost:8080/api/members \
  -H "Content-Type: application/json" \
  -d '{
    "name": "이영희",
    "email": "lee@example.com",
    "age": 28
  }'

# 전체 회원 조회
curl -X GET http://localhost:8080/api/members
```

## 프로젝트 구조
```
src/main/java/org/example/
├── Demo1Application.java          # 메인 애플리케이션 클래스
├── entity/
│   └── Member.java                 # 회원 엔티티
├── repository/
│   └── MemberRepository.java       # 회원 리포지토리
├── service/
│   └── MemberService.java          # 회원 서비스
├── controller/
│   └── MemberController.java       # 회원 컨트롤러
└── dto/
    ├── MemberCreateRequest.java    # 회원 생성 요청 DTO
    └── MemberResponse.java         # 회원 응답 DTO
```
