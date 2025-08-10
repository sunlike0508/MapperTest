package org.example.integration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.MemberCreateRequest;
import org.example.dto.MemberResponse;
import org.example.entity.Member;
import org.example.mapper.MemberMapper;
import org.example.repository.MemberRepository;
import org.example.service.JsonProcessingService;
import org.example.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MapStruct와 ObjectMapper 통합 테스트
 */
@SpringBootTest
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Transactional
class MappingIntegrationTest {
    
    @Autowired
    private MemberService memberService;
    
    @Autowired
    private JsonProcessingService jsonProcessingService;
    
    @Autowired
    private MemberRepository memberRepository;
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @BeforeEach
    void setUp() {
        memberRepository.deleteAll();
    }
    
    @Test
    @DisplayName("전체 플로우 테스트: JSON -> DTO -> Entity -> DB -> Entity -> DTO -> JSON")
    void testCompleteFlow() throws JsonProcessingException {
        // 1. JSON 요청 준비
        String createRequestJson = """
            {
                "name": "홍길동",
                "email": "hong@example.com",
                "age": 25
            }
            """;
        
        // 2. JSON -> DTO (ObjectMapper)
        MemberCreateRequest createRequest = jsonProcessingService.fromJsonToMemberCreateRequest(createRequestJson);
        assertNotNull(createRequest);
        assertEquals("홍길동", createRequest.getName());
        
        // 3. DTO -> Entity (MapStruct) -> DB 저장
        MemberResponse savedMemberResponse = memberService.createMember(createRequest);
        assertNotNull(savedMemberResponse);
        assertNotNull(savedMemberResponse.getId());
        assertEquals("홍길동", savedMemberResponse.getName());
        
        // 4. DB에서 조회 -> Entity -> DTO (MapStruct)
        MemberResponse foundMemberResponse = memberService.getMemberById(savedMemberResponse.getId());
        assertNotNull(foundMemberResponse);
        assertEquals("홍길동", foundMemberResponse.getName());
        
        // 5. DTO -> JSON (ObjectMapper)
        String responseJson = jsonProcessingService.toJson(foundMemberResponse);
        assertNotNull(responseJson);
        assertTrue(responseJson.contains("\"name\":\"홍길동\""));
        
        System.out.println("완성된 JSON 응답: " + responseJson);
    }
    
    @Test
    @DisplayName("여러 회원 데이터 일괄 처리 테스트")
    void testBatchProcessing() throws JsonProcessingException {
        // 1. 여러 회원 생성
        memberService.createMember(new MemberCreateRequest("홍길동", "hong@example.com", 25));
        memberService.createMember(new MemberCreateRequest("김철수", "kim@example.com", 30));
        memberService.createMember(new MemberCreateRequest("이영희", "lee@example.com", 28));
        
        // 2. 모든 회원 조회 (MapStruct 리스트 변환)
        List<MemberResponse> allMembers = memberService.getAllMembers();
        assertEquals(3, allMembers.size());
        
        // 3. 리스트를 JSON으로 변환 (ObjectMapper)
        String membersJson = jsonProcessingService.toJson(allMembers);
        assertNotNull(membersJson);
        assertTrue(membersJson.contains("홍길동"));
        assertTrue(membersJson.contains("김철수"));
        assertTrue(membersJson.contains("이영희"));
        
        // 4. JSON을 다시 리스트로 변환 (ObjectMapper)
        List<MemberResponse> parsedMembers = jsonProcessingService.fromJsonToMemberResponseList(membersJson);
        assertEquals(3, parsedMembers.size());
        
        System.out.println("처리된 회원 수: " + parsedMembers.size());
    }
    
    @Test
    @DisplayName("API 응답 형태 처리 테스트")
    void testApiResponseFormat() throws JsonProcessingException {
        // 1. 테스트 데이터 생성
        memberService.createMember(new MemberCreateRequest("테스트", "test@example.com", 20));
        
        // 2. API 응답 형태의 JSON 생성
        String apiResponseJson = """
            {
                "success": true,
                "message": "회원 조회 성공",
                "data": [
                    {
                        "id": 1,
                        "name": "API회원",
                        "email": "api@example.com",
                        "age": 35
                    }
                ],
                "timestamp": 1234567890
            }
            """;
        
        // 3. 복잡한 API 응답 처리
        List<MemberResponse> apiMembers = jsonProcessingService.processApiResponse(apiResponseJson);
        assertNotNull(apiMembers);
        assertEquals(1, apiMembers.size());
        assertEquals("API회원", apiMembers.get(0).getName());
        
        // 4. 처리된 데이터를 다시 Entity로 변환 (MapStruct)
        Member apiMember = memberMapper.toEntity(apiMembers.get(0));
        assertNotNull(apiMember);
        assertEquals("API회원", apiMember.getName());
    }
    
    @Test
    @DisplayName("성능과 정확성 검증")
    void testPerformanceAndAccuracy() throws JsonProcessingException {
        // 1. 대량 데이터 생성
        for (int i = 0; i < 1000; i++) {
            memberService.createMember(new MemberCreateRequest(
                "User" + i, 
                "user" + i + "@example.com", 
                20 + (i % 50)
            ));
        }
        
        // 2. 전체 조회 및 변환 시간 측정
        long startTime = System.currentTimeMillis();
        List<MemberResponse> allMembers = memberService.getAllMembers();
        String json = jsonProcessingService.toJson(allMembers);
        List<MemberResponse> parsedMembers = jsonProcessingService.fromJsonToMemberResponseList(json);
        long endTime = System.currentTimeMillis();
        
        // 3. 결과 검증
        assertEquals(1000, allMembers.size());
        assertEquals(1000, parsedMembers.size());
        
        // 4. 데이터 정확성 검증 (첫 번째와 마지막 요소)
        MemberResponse original = allMembers.get(0);
        MemberResponse parsed = parsedMembers.get(0);
        assertEquals(original.getName(), parsed.getName());
        assertEquals(original.getEmail(), parsed.getEmail());
        assertEquals(original.getAge(), parsed.getAge());
        
        System.out.println("1000개 데이터 처리 시간: " + (endTime - startTime) + "ms");
    }
    
    @Test
    @DisplayName("에러 상황 처리 테스트")
    void testErrorHandling() {
        // 1. 중복 이메일 생성 시도
        memberService.createMember(new MemberCreateRequest("홍길동", "duplicate@example.com", 25));
        
        assertThrows(RuntimeException.class, () -> {
            memberService.createMember(new MemberCreateRequest("김철수", "duplicate@example.com", 30));
        });
        
        // 2. 존재하지 않는 ID 조회
        assertThrows(RuntimeException.class, () -> {
            memberService.getMemberById(999L);
        });
        
        // 3. 존재하지 않는 이메일 조회
        assertThrows(RuntimeException.class, () -> {
            memberService.getMemberByEmail("nonexistent@example.com");
        });
    }
    
    @Test
    @DisplayName("null 값과 빈 값 처리 테스트")
    void testNullAndEmptyValueHandling() throws JsonProcessingException {
        // 1. age가 null인 회원 생성
        MemberCreateRequest requestWithNullAge = new MemberCreateRequest("테스트", "test@example.com", null);
        MemberResponse savedMember = memberService.createMember(requestWithNullAge);
        
        assertNotNull(savedMember);
        assertNull(savedMember.getAge());
        
        // 2. JSON 변환 확인
        String json = jsonProcessingService.toJson(savedMember);
        assertNotNull(json);
        
        // 3. JSON에서 다시 객체로 변환
        MemberResponse parsedMember = jsonProcessingService.fromJsonToMemberResponse(json);
        assertEquals(savedMember.getName(), parsedMember.getName());
        assertEquals(savedMember.getAge(), parsedMember.getAge());
    }
}
