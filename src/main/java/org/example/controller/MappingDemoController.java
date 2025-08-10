package org.example.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.example.dto.MemberCreateRequest;
import org.example.dto.MemberResponse;
import org.example.entity.Member;
import org.example.mapper.MemberMapper;
import org.example.service.JsonProcessingService;
import org.example.service.MemberService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * MapStruct와 ObjectMapper 사용 예시를 보여주는 데모 컨트롤러
 */
@RestController
@RequestMapping("/api/demo")
public class MappingDemoController {
    
    private final MemberService memberService;
    private final JsonProcessingService jsonProcessingService;
    private final MemberMapper memberMapper;
    
    public MappingDemoController(
            MemberService memberService,
            JsonProcessingService jsonProcessingService,
            MemberMapper memberMapper) {
        this.memberService = memberService;
        this.jsonProcessingService = jsonProcessingService;
        this.memberMapper = memberMapper;
    }
    
    /**
     * MapStruct 매핑 예시 - DTO 변환 과정 보여주기
     */
    @PostMapping("/mapstruct-demo")
    public ResponseEntity<Map<String, Object>> demonstrateMapStruct(@RequestBody MemberCreateRequest request) {
        
        // 1. CreateRequest -> Entity (MapStruct)
        Member entity = memberMapper.toEntity(request);
        
        // 2. Entity 저장 시뮬레이션
        Member savedEntity = new Member(entity.getName(), entity.getEmail(), entity.getAge());
        savedEntity.setId(System.currentTimeMillis()); // 임시 ID
        
        // 3. Entity -> Response DTO (MapStruct)  
        MemberResponse response = memberMapper.toResponse(savedEntity);
        
        // 결과 반환
        Map<String, Object> result = Map.of(
            "step1_createRequest", request,
            "step2_entity", savedEntity,
            "step3_responseDto", response,
            "mapping_tool", "MapStruct",
            "performance", "매우 빠름 (컴파일 타임 코드 생성)"
        );
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * ObjectMapper 사용 예시 - JSON 처리 과정 보여주기
     */
    @PostMapping("/objectmapper-demo")
    public ResponseEntity<Map<String, Object>> demonstrateObjectMapper(@RequestBody String jsonString) throws JsonProcessingException {
        
        // 1. JSON String -> DTO (ObjectMapper)
        MemberCreateRequest request = jsonProcessingService.fromJsonToMemberCreateRequest(jsonString);
        
        // 2. 처리된 DTO를 다시 JSON으로 (ObjectMapper)
        String processedJson = jsonProcessingService.toJson(request);
        
        // 3. JSON을 Map으로 파싱 (ObjectMapper)
        Map<String, Object> jsonAsMap = jsonProcessingService.fromJsonToMap(jsonString);
        
        // 결과 반환
        Map<String, Object> result = Map.of(
            "step1_originalJson", jsonString,
            "step2_parsedDto", request,
            "step3_regeneratedJson", processedJson,
            "step4_asMap", jsonAsMap,
            "mapping_tool", "ObjectMapper",
            "performance", "상대적으로 느림 (런타임 리플렉션)"
        );
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 성능 비교 데모 - 간단한 실시간 벤치마크
     */
    @GetMapping("/performance-comparison")
    public ResponseEntity<Map<String, Object>> performanceComparison() throws JsonProcessingException {
        
        // 테스트 데이터 준비
        Member testMember = new Member("성능테스트", "performance@test.com", 25);
        testMember.setId(1L);
        
        String testJson = """
            {
                "id": 1,
                "name": "성능테스트",
                "email": "performance@test.com", 
                "age": 25
            }
            """;
        
        int iterations = 10000;
        
        // MapStruct 성능 측정 (Entity -> DTO)
        long mapStructStart = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            MemberResponse response = memberMapper.toResponse(testMember);
        }
        long mapStructTime = System.nanoTime() - mapStructStart;
        
        // 수동 변환 성능 측정
        long manualStart = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            MemberResponse response = new MemberResponse(testMember);
        }
        long manualTime = System.nanoTime() - manualStart;
        
        // ObjectMapper 성능 측정 (JSON -> DTO)
        long objectMapperStart = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            MemberResponse response = jsonProcessingService.fromJsonToMemberResponse(testJson);
        }
        long objectMapperTime = System.nanoTime() - objectMapperStart;
        
        Map<String, Object> results = Map.of(
            "iterations", iterations,
            "mapstruct_time_ns", mapStructTime,
            "manual_conversion_time_ns", manualTime,
            "objectmapper_time_ns", objectMapperTime,
            "mapstruct_per_operation_ns", mapStructTime / iterations,
            "manual_per_operation_ns", manualTime / iterations,
            "objectmapper_per_operation_ns", objectMapperTime / iterations,
            "fastest", mapStructTime < manualTime ? "MapStruct" : "Manual",
            "slowest", "ObjectMapper (JSON 파싱 오버헤드)"
        );
        
        return ResponseEntity.ok(results);
    }
}
