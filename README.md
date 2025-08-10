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

## 🆚 MapStruct vs ObjectMapper 비교

### 근본적 차이점

| 구분 | MapStruct | ObjectMapper |
|------|-----------|--------------|
| **용도** | 객체 간 매핑 (Java Object ↔ Java Object) | JSON 직렬화/역직렬화 (Java Object ↔ JSON String) |
| **처리 시점** | 컴파일 타임 | 런타임 |
| **성능** | 매우 빠름 (코드 생성) | 상대적으로 느림 (리플렉션) |
| **타입 안전성** | 컴파일 시 검증 | 런타임 시 검증 |
| **메모리 사용** | 적음 | 많음 (메타데이터 캐싱) |

### 사용 시나리오 비교

```java
// ❌ 잘못된 사용 - MapStruct로 JSON 처리 시도
@Mapper
public interface WrongMapper {
    Member fromJson(String json);  // 불가능! MapStruct는 JSON을 다루지 않음
}

// ✅ 올바른 사용 1 - ObjectMapper로 JSON 처리
String json = """
    {
        "name": "홍길동",
        "email": "hong@example.com",
        "age": 30
    }
    """;
Member member = objectMapper.readValue(json, Member.class);

// ✅ 올바른 사용 2 - MapStruct로 객체 간 매핑
MemberResponse response = memberMapper.toResponse(member);
```

---

## 🤔 JSON → 객체 변환에 ObjectMapper를 사용하는 이유

### 1. JSON은 문자열 데이터
```java
// JSON은 단순한 문자열
String jsonString = """
    {
        "name": "홍길동",
        "age": 30,
        "email": "hong@example.com"
    }
    """;

// Java 객체는 타입이 있는 구조체
public class Member {
    private String name;
    private Integer age;
    private String email;
}
```

### 2. MapStruct의 한계
```java
@Mapper
public interface MemberMapper {
    // ✅ 가능: 타입이 명확한 객체 간 매핑
    MemberResponse toResponse(Member member);
    
    // ❌ 불가능: String은 구조를 알 수 없음
    Member fromJsonString(String json);  // 컴파일 에러!
    
    // ❌ 불가능: JSON의 구조는 런타임에만 알 수 있음
    Member parseJson(String json);
}
```

### 3. ObjectMapper가 필요한 이유

#### 동적 파싱이 필요
```java
// 런타임에 JSON 구조 분석
public Member parseJsonToMember(String json) {
    JsonNode node = objectMapper.readTree(json);
    
    // JSON 구조를 동적으로 탐색
    String name = node.get("name").asText();
    Integer age = node.get("age").asInt();
    String email = node.get("email").asText();
    
    return new Member(name, email, age);
}
```

#### 타입 정보 추론
```java
// ObjectMapper는 리플렉션으로 타입 정보를 분석
Member member = objectMapper.readValue(json, Member.class);
                                            // ↑ 런타임에 Member.class 정보로 매핑
```

### 4. 실제 처리 과정 비교

```java
// ObjectMapper 처리 과정 (런타임)
String json = """{"name":"홍길동","age":30}""";

// 1. JSON 문자열 파싱 → JsonNode 트리 구조
// 2. 대상 클래스(Member.class) 리플렉션 분석
// 3. 필드/setter 메서드 매핑
// 4. 타입 변환 (String "30" → Integer 30)
Member member = objectMapper.readValue(json, Member.class);

// MapStruct 처리 과정 (컴파일 타임)
// 컴파일러가 이미 생성한 코드 실행 (런타임 분석 없음)
MemberResponse response = memberMapper.toResponse(member);
```

---

## ⚙️ 컴파일 타임 vs 런타임 & 리플렉션 개념

### 컴파일 타임 (Compile Time)

#### 정의
- 소스코드가 바이트코드(.class)로 변환되는 시점
- 코드 작성 후 `javac` 또는 `gradle build` 실행하는 순간

#### 특징
```java
// 컴파일 타임에 이미 모든 것이 결정됨
public class CompileTimeExample {
    // 1. 타입 검증
    String name = "홍길동";  // ✅ String 타입 확인
    String name = 123;      // ❌ 컴파일 에러
    
    // 2. 메서드 존재 여부 검증
    member.getName();       // ✅ getName() 메서드 존재 확인
    member.getAge2();       // ❌ 컴파일 에러 (메서드 없음)
}
```

#### MapStruct의 컴파일 타임 코드 생성
```java
// 개발자가 작성한 인터페이스
@Mapper(componentModel = "spring")
public interface MemberMapper {
    MemberResponse toResponse(Member member);
}

// 컴파일 시점에 MapStruct가 자동 생성하는 구현체
@Component
public class MemberMapperImpl implements MemberMapper {
    @Override
    public MemberResponse toResponse(Member member) {
        if (member == null) return null;
        
        MemberResponse response = new MemberResponse();
        response.setId(member.getId());           // ← 컴파일 시점에 생성된 코드
        response.setName(member.getName());       // ← 런타임 분석 없음
        response.setEmail(member.getEmail());     // ← 빠른 실행
        response.setAge(member.getAge());
        return response;
    }
}
```

### 런타임 (Runtime)

#### 정의
- 컴파일된 프로그램이 실제로 실행되는 시점
- JVM이 .class 파일을 로드하고 실행하는 순간

#### 특징
```java
// 런타임에 동적으로 결정되는 것들
public class RuntimeExample {
    public void dynamicProcessing() {
        // 1. 사용자 입력 (런타임에 결정)
        Scanner scanner = new Scanner(System.in);
        String userInput = scanner.nextLine();  // 실행 시점에 값 결정
        
        // 2. 네트워크 응답 (런타임에 결정)
        String apiResponse = callExternalApi();  // 응답 내용 미리 알 수 없음
        
        // 3. 파일 내용 (런타임에 결정)
        String fileContent = readFile("config.json");  // 파일 내용 동적
    }
}
```

### 리플렉션 (Reflection)

#### 정의
런타임에 클래스의 정보(메서드, 필드, 생성자 등)를 분석하고 조작하는 기능

#### ObjectMapper의 리플렉션 사용 예시
```java
// ObjectMapper 내부에서 일어나는 리플렉션 과정
public Member deserializeJson(String json) throws Exception {
    // 1. 클래스 정보 분석 (런타임)
    Class<?> memberClass = Member.class;
    Field[] fields = memberClass.getDeclaredFields();  // 리플렉션으로 필드 정보 획득
    
    // 2. JSON 파싱
    JsonNode jsonNode = parseJson(json);
    
    // 3. 객체 생성 (리플렉션)
    Constructor<?> constructor = memberClass.getConstructor();
    Object memberInstance = constructor.newInstance();  // 리플렉션으로 객체 생성
    
    // 4. 필드별 값 할당 (리플렉션)
    for (Field field : fields) {
        field.setAccessible(true);  // private 필드 접근 가능하게
        
        String fieldName = field.getName();
        Object jsonValue = jsonNode.get(fieldName).asText();
        
        // 타입 변환 후 할당 (리플렉션)
        field.set(memberInstance, convertType(jsonValue, field.getType()));
    }
    
    return (Member) memberInstance;
}
```

### 성능 영향 비교

```java
// 성능 테스트 예시
@Component
public class PerformanceTest {
    
    private final MemberMapper memberMapper;
    private final ObjectMapper objectMapper;
    
    public void performanceComparison() {
        Member member = new Member("홍길동", "hong@example.com", 30);
        String json = """{"name":"홍길동","email":"hong@example.com","age":30}""";
        
        // MapStruct (컴파일 타임 생성 코드) - 매우 빠름
        long start1 = System.nanoTime();
        for (int i = 0; i < 100000; i++) {
            MemberResponse response = memberMapper.toResponse(member);  // 단순 메서드 호출
        }
        long mapStructTime = System.nanoTime() - start1;
        
        // ObjectMapper (런타임 리플렉션) - 상대적으로 느림
        long start2 = System.nanoTime();
        for (int i = 0; i < 100000; i++) {
            try {
                Member parsedMember = objectMapper.readValue(json, Member.class);  // 리플렉션 + 파싱
            } catch (Exception e) {}
        }
        long objectMapperTime = System.nanoTime() - start2;
        
        System.out.println("MapStruct: " + mapStructTime + " ns");
        System.out.println("ObjectMapper: " + objectMapperTime + " ns");
        // 결과: MapStruct가 보통 5-10배 빠름
    }
}
```

### 실무에서의 선택 기준

```java
@RestController
public class ApiController {
    
    private final ObjectMapper objectMapper;
    private final MemberMapper memberMapper;
    
    @PostMapping("/members")
    public ResponseEntity<MemberResponse> createMember(
            @RequestBody String jsonRequest  // ← HTTP Body는 문자열
    ) throws JsonProcessingException {
        
        // 1단계: JSON → DTO (ObjectMapper 필수)
        // 이유: HTTP 요청은 문자열이므로 파싱 필요
        MemberCreateRequest request = objectMapper.readValue(jsonRequest, MemberCreateRequest.class);
        
        // 2단계: DTO → Entity (MapStruct 사용)
        // 이유: 둘 다 Java 객체이므로 MapStruct가 효율적
        Member member = memberMapper.toEntity(request);
        
        // 3단계: 비즈니스 로직 처리
        Member savedMember = memberService.save(member);
        
        // 4단계: Entity → Response DTO (MapStruct 사용)
        // 이유: 둘 다 Java 객체이므로 MapStruct가 효율적
        MemberResponse response = memberMapper.toResponse(savedMember);
        
        return ResponseEntity.ok(response);
        // 5단계: Response DTO → JSON (Spring이 ObjectMapper로 자동 처리)
    }
}
```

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
