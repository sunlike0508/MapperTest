package org.example.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.MemberCreateRequest;
import org.example.dto.MemberResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ObjectMapper 기능 테스트
 */
@SpringBootTest
class JsonProcessingServiceTest {
    
    private JsonProcessingService jsonProcessingService;
    private MemberResponse testMember;
    private String testMemberJson;
    
    @BeforeEach
    void setUp() {
        jsonProcessingService = new JsonProcessingService(new ObjectMapper());
        testMember = new MemberResponse(1L, "홍길동", "hong@example.com", 25);
        testMemberJson = """
            {
                "id": 1,
                "name": "홍길동",
                "email": "hong@example.com",
                "age": 25
            }
            """;
    }
    
    @Test
    @DisplayName("객체를 JSON 문자열로 변환")
    void testToJson() throws JsonProcessingException {
        // when
        String json = jsonProcessingService.toJson(testMember);
        
        // then
        assertNotNull(json);
        assertTrue(json.contains("\"id\":1"));
        assertTrue(json.contains("\"name\":\"홍길동\""));
        assertTrue(json.contains("\"email\":\"hong@example.com\""));
        assertTrue(json.contains("\"age\":25"));
    }
    
    @Test
    @DisplayName("JSON 문자열을 MemberResponse로 변환")
    void testFromJsonToMemberResponse() throws JsonProcessingException {
        // when
        MemberResponse member = jsonProcessingService.fromJsonToMemberResponse(testMemberJson);
        
        // then
        assertNotNull(member);
        assertEquals(1L, member.getId());
        assertEquals("홍길동", member.getName());
        assertEquals("hong@example.com", member.getEmail());
        assertEquals(25, member.getAge());
    }
    
    @Test
    @DisplayName("JSON 문자열을 MemberCreateRequest로 변환")
    void testFromJsonToMemberCreateRequest() throws JsonProcessingException {
        // given
        String createRequestJson = """
            {
                "name": "김철수",
                "email": "kim@example.com",
                "age": 30
            }
            """;
        
        // when
        MemberCreateRequest request = jsonProcessingService.fromJsonToMemberCreateRequest(createRequestJson);
        
        // then
        assertNotNull(request);
        assertEquals("김철수", request.getName());
        assertEquals("kim@example.com", request.getEmail());
        assertEquals(30, request.getAge());
    }
    
    @Test
    @DisplayName("JSON 배열을 MemberResponse 리스트로 변환")
    void testFromJsonToMemberResponseList() throws JsonProcessingException {
        // given
        String jsonArray = """
            [
                {
                    "id": 1,
                    "name": "홍길동",
                    "email": "hong@example.com",
                    "age": 25
                },
                {
                    "id": 2,
                    "name": "김철수",
                    "email": "kim@example.com",
                    "age": 30
                }
            ]
            """;
        
        // when
        List<MemberResponse> members = jsonProcessingService.fromJsonToMemberResponseList(jsonArray);
        
        // then
        assertNotNull(members);
        assertEquals(2, members.size());
        
        MemberResponse member1 = members.get(0);
        assertEquals(1L, member1.getId());
        assertEquals("홍길동", member1.getName());
        
        MemberResponse member2 = members.get(1);
        assertEquals(2L, member2.getId());
        assertEquals("김철수", member2.getName());
    }
    
    @Test
    @DisplayName("JSON을 Map으로 변환")
    void testFromJsonToMap() throws JsonProcessingException {
        // when
        Map<String, Object> map = jsonProcessingService.fromJsonToMap(testMemberJson);
        
        // then
        assertNotNull(map);
        assertEquals(1, map.get("id"));
        assertEquals("홍길동", map.get("name"));
        assertEquals("hong@example.com", map.get("email"));
        assertEquals(25, map.get("age"));
    }
    
    @Test
    @DisplayName("JSON을 JsonNode로 변환")
    void testFromJsonToJsonNode() throws JsonProcessingException {
        // when
        JsonNode jsonNode = jsonProcessingService.fromJsonToJsonNode(testMemberJson);
        
        // then
        assertNotNull(jsonNode);
        assertTrue(jsonNode.has("id"));
        assertTrue(jsonNode.has("name"));
        assertEquals(1, jsonNode.get("id").asInt());
        assertEquals("홍길동", jsonNode.get("name").asText());
    }
    
    @Test
    @DisplayName("복잡한 API 응답 처리")
    void testProcessApiResponse() throws JsonProcessingException {
        // given
        String apiResponseJson = """
            {
                "success": true,
                "message": "데이터 조회 성공",
                "data": [
                    {
                        "id": 1,
                        "name": "홍길동",
                        "email": "hong@example.com",
                        "age": 25
                    },
                    {
                        "id": 2,
                        "name": "김철수",
                        "email": "kim@example.com",
                        "age": 30
                    }
                ],
                "timestamp": 1234567890
            }
            """;
        
        // when
        List<MemberResponse> members = jsonProcessingService.processApiResponse(apiResponseJson);
        
        // then
        assertNotNull(members);
        assertEquals(2, members.size());
        assertEquals("홍길동", members.get(0).getName());
        assertEquals("김철수", members.get(1).getName());
    }
    
    @Test
    @DisplayName("data 필드가 없는 API 응답 처리")
    void testProcessApiResponseWithoutData() throws JsonProcessingException {
        // given
        String apiResponseJson = """
            {
                "success": false,
                "message": "데이터 없음"
            }
            """;
        
        // when
        List<MemberResponse> members = jsonProcessingService.processApiResponse(apiResponseJson);
        
        // then
        assertNotNull(members);
        assertTrue(members.isEmpty());
    }
    
    @Test
    @DisplayName("잘못된 JSON 형식 처리")
    void testInvalidJsonHandling() {
        // given
        String invalidJson = "{ invalid json }";
        
        // when & then
        assertThrows(JsonProcessingException.class, () -> {
            jsonProcessingService.fromJsonToMemberResponse(invalidJson);
        });
    }
    
    @Test
    @DisplayName("필드가 누락된 JSON 처리")
    void testMissingFieldsJson() throws JsonProcessingException {
        // given
        String incompleteJson = """
            {
                "name": "홍길동",
                "email": "hong@example.com"
            }
            """;
        
        // when
        MemberResponse member = jsonProcessingService.fromJsonToMemberResponse(incompleteJson);
        
        // then
        assertNotNull(member);
        assertEquals("홍길동", member.getName());
        assertEquals("hong@example.com", member.getEmail());
        assertNull(member.getId());
        assertNull(member.getAge());
    }
}
