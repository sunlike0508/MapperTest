# ObjectMapper & MapStruct 가이드

이 프로젝트는 Spring Boot에서 **Jackson ObjectMapper**와 **MapStruct**를 활용한 JSON 처리 및 객체 매핑에 대한 실습 예제입니다.

## 📋 목차

1. [프로젝트 개요](#프로젝트-개요)
2. [Jackson ObjectMapper](#jackson-objectmapper)
3. [MapStruct](#mapstruct)
4. [프로젝트 구조](#프로젝트-구조)
5. [실행 방법](#실행-방법)
6. [API 예제](#api-예제)

---

## 📌 프로젝트 개요

### 주요 기술 스택
- **Spring Boot 3.5.4**
- **Java 23**
- **Jackson ObjectMapper** - JSON 직렬화/역직렬화
- **MapStruct 1.6.0** - 객체 간 매핑
- **Spring Data JPA** - 데이터 접근
- **H2 Database** - 인메모리 데이터베이스

### 핵심 학습 목표
- Jackson ObjectMapper를 이용한 JSON 처리
- MapStruct를 이용한 효율적인 객체 매핑
- Entity, DTO, Request/Response 객체 간의 변환
- 실제 프로젝트에서의 활용 패턴

---

## 🔧 Jackson ObjectMapper

### 주요 특징
Jackson ObjectMapper는 Java 객체와 JSON 간의 직렬화/역직렬화를 담당하는 핵심 라이브러리입니다.

### 설정 (`JacksonConfig.java`)

```java
@Configuration
public class JacksonConfig {
    
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // JSON에 없는 필드가 있어도 에러 안남
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        // 날짜를 타임스탬프가 아닌 문자열로 직렬화
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        
        // Java 8 Time API 지원
        mapper.registerModule(new JavaTimeModule());
        
        // null 필드는 JSON에서 제외
        mapper.configure(SerializationFeature.WRITE_NULL_MAP_VALUES, false);
        
        return mapper;
    }
}
```

### 주요 기능

#### 1. 기본 직렬화/역직렬화
```java
// 객체 → JSON
String json = objectMapper.writeValueAsString(memberResponse);

// JSON → 객체
MemberResponse member = objectMapper.readValue(json, MemberResponse.class);
```

#### 2. 컬렉션 처리
```java
// JSON → List
List<MemberResponse> members = objectMapper.readValue(json, 
    new TypeReference<List<MemberResponse>>() {});
```

#### 3. 동적 JSON 처리
```java
// JSON → Map (동적 처리)
Map<String, Object> map = objectMapper.readValue(json, 
    new TypeReference<Map<String, Object>>() {});

// JSON → JsonNode (트리 탐색)
JsonNode rootNode = objectMapper.readTree(json);
JsonNode dataNode = rootNode.get("data");
```

#### 4. 복잡한 API 응답 처리
```java
public List<MemberResponse> processApiResponse(String apiResponseJson) {
    JsonNode rootNode = objectMapper.readTree(apiResponseJson);
    JsonNode dataNode = rootNode.get("data");
    
    if (dataNode != null && dataNode.isArray()) {
        return objectMapper.convertValue(dataNode, 
            new TypeReference<List<MemberResponse>>() {});
    }
    return List.of();
}
```

### ObjectMapper 주요 설정 옵션

| 설정 | 설명 | 기본값 |
|------|------|--------|
| `FAIL_ON_UNKNOWN_PROPERTIES` | JSON에 정의되지 않은 필드 처리 | true |
| `WRITE_DATES_AS_TIMESTAMPS` | 날짜 타임스탬프 여부 | true |
| `WRITE_NULL_MAP_VALUES` | null 값 직렬화 여부 | true |
| `INDENT_OUTPUT` | JSON 포맷팅 여부 | false |

---

## 🗺️ MapStruct

### 주요 특징
MapStruct는 컴파일 타임에 매핑 코드를 자동 생성하는 코드 생성기입니다.

### 의존성 설정 (`build.gradle`)
```gradle
dependencies {
    // MapStruct
    implementation 'org.mapstruct:mapstruct:1.6.0'
    annotationProcessor 'org.mapstruct:mapstruct-processor:1.6.0'
}
```

### 매퍼 인터페이스 (`MemberMapper.java`)

```java
@Mapper(componentModel = "spring")
public interface MemberMapper {
    
    MemberMapper INSTANCE = Mappers.getMapper(MemberMapper.class);
    
    // Entity → Response DTO
    MemberResponse toResponse(Member member);
    
    // Entity List → Response DTO List
    List<MemberResponse> toResponseList(List<Member> members);
    
    // CreateRequest DTO → Entity (ID 제외)
    @Mapping(target = "id", ignore = true)
    Member toEntity(MemberCreateRequest request);
    
    // Response DTO → Entity
    Member toEntity(MemberResponse response);
}
```

### MapStruct 주요 어노테이션

| 어노테이션 | 설명 | 예제 |
|-----------|------|------|
| `@Mapper` | 매퍼 인터페이스 정의 | `@Mapper(componentModel = "spring")` |
| `@Mapping` | 필드 매핑 규칙 정의 | `@Mapping(target = "id", ignore = true)` |
| `@Mappings` | 여러 매핑 규칙 정의 | `@Mappings({...})` |
| `@Named` | 커스텀 매핑 메서드 명명 | `@Named("customMapping")` |

### MapStruct vs 수동 매핑 비교

#### 수동 매핑 (기존 방식)
```java
public MemberResponse toResponse(Member member) {
    if (member == null) return null;
    
    MemberResponse response = new MemberResponse();
    response.setId(member.getId());
    response.setName(member.getName());
    response.setEmail(member.getEmail());
    response.setAge(member.getAge());
    return response;
}
```

#### MapStruct 매핑
```java
@Mapper(componentModel = "spring")
public interface MemberMapper {
    MemberResponse toResponse(Member member);  // 자동 생성!
}
```

### MapStruct 장점

1. **컴파일 타임 코드 생성** - 런타임 오버헤드 없음
2. **타입 안전성** - 컴파일 시점에 타입 검증
3. **성능** - Reflection 사용하지 않아 빠름
4. **유지보수성** - 인터페이스만 정의하면 구현체 자동 생성

---

## 📁 프로젝트 구조

```
src/main/java/org/example/
├── config/
│   └── JacksonConfig.java           # ObjectMapper 설정
├── controller/
│   ├── JsonController.java          # JSON 처리 예제 컨트롤러
│   ├── MappingDemoController.java   # MapStruct 데모 컨트롤러
│   └── MemberController.java        # 멤버 CRUD 컨트롤러
├── dto/
│   ├── MemberCreateRequest.java     # 멤버 생성 요청 DTO
│   └── MemberResponse.java          # 멤버 응답 DTO
├── entity/
│   └── Member.java                  # 멤버 엔티티
├── mapper/
│   └── MemberMapper.java            # MapStruct 매퍼
├── repository/
│   └── MemberRepository.java        # 멤버 레포지토리
├── service/
│   ├── JsonProcessingService.java   # JSON 처리 서비스
│   └── MemberService.java           # 멤버 비즈니스 로직
└── Demo1Application.java            # 메인 애플리케이션 클래스
```

### 레이어별 역할

- **Controller**: HTTP 요청/응답 처리, JSON ↔ DTO 변환
- **Service**: 비즈니스 로직, DTO ↔ Entity 변환 (MapStruct 사용)
- **Repository**: 데이터 접근 계층
- **Entity**: 데이터베이스 테이블 매핑 객체
- **DTO**: 데이터 전송 객체 (Request/Response)

---

## 🚀 실행 방법

### 1. 프로젝트 빌드
```bash
./gradlew build
```

### 2. 애플리케이션 실행
```bash
./gradlew bootRun
```

### 3. H2 데이터베이스 콘솔 접근
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (비어있음)

---

## 🌐 API 예제

### 멤버 생성
```bash
POST http://localhost:8080/api/members
Content-Type: application/json

{
    "name": "홍길동",
    "email": "hong@example.com",
    "age": 30
}
```

### 멤버 목록 조회
```bash
GET http://localhost:8080/api/members
```

### JSON 처리 데모
```bash
# JSON을 Map으로 변환
POST http://localhost:8080/api/json/to-map
Content-Type: application/json

{
    "name": "테스트",
    "value": 123,
    "active": true
}

# JSON을 JsonNode로 변환
POST http://localhost:8080/api/json/to-node
Content-Type: application/json

{
    "user": {
        "id": 1,
        "profile": {
            "name": "홍길동"
        }
    }
}
```

### MapStruct 매핑 데모
```bash
GET http://localhost:8080/api/mapping/demo
```

---

## 📚 추가 학습 자료

### Jackson ObjectMapper
- [Jackson 공식 문서](https://github.com/FasterXML/jackson)
- [Jackson 어노테이션 가이드](https://github.com/FasterXML/jackson-annotations/wiki/Jackson-Annotations)
- [Spring Boot Jackson 설정](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.json)

### MapStruct
- [MapStruct 공식 문서](https://mapstruct.org/)
- [MapStruct 레퍼런스 가이드](https://mapstruct.org/documentation/stable/reference/html/)
- [MapStruct Spring 통합](https://mapstruct.org/documentation/stable/reference/html/#spring)

### 모범 사례
1. **DTO 설계**: 계층 간 데이터 전송에 최적화
2. **매핑 전략**: 복잡한 매핑은 커스텀 메서드 활용
3. **성능 고려**: MapStruct > ModelMapper > 수동 매핑
4. **테스트**: 매핑 로직에 대한 단위 테스트 작성

---

## 🔍 실무 팁

### ObjectMapper 최적화
- `ObjectMapper`는 무거운 객체이므로 싱글톤으로 사용
- `TypeReference`를 static final로 선언하여 재사용
- 대용량 JSON 처리시 Streaming API 고려

### MapStruct 활용
- 복잡한 매핑 로직은 `@AfterMapping`으로 후처리
- 성능이 중요한 곳에서는 MapStruct 우선 고려
- 매핑 메서드명은 명확하고 일관성 있게 작성

### 에러 처리
- JSON 파싱 에러에 대한 적절한 예외 처리
- null 안전성을 고려한 매핑 로직 구현
- 로깅을 통한 디버깅 지원

---

*이 가이드는 Jackson ObjectMapper와 MapStruct의 실무 활용에 중점을 둔 학습 자료입니다. 추가 질문이나 개선 사항은 이슈로 등록해 주세요.*
