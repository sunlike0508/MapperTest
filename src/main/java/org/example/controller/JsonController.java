package org.example.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import org.example.dto.MemberResponse;
import org.example.service.JsonProcessingService;
import org.example.service.MemberService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * ObjectMapper 기능 시연을 위한 JSON 처리 컨트롤러
 */
@RestController
@RequestMapping("/api/json")
public class JsonController {
    
    private final JsonProcessingService jsonProcessingService;
    private final MemberService memberService;
    
    public JsonController(JsonProcessingService jsonProcessingService, MemberService memberService) {
        this.jsonProcessingService = jsonProcessingService;
        this.memberService = memberService;
    }
    
    /**
     * 모든 회원 데이터를 JSON 문자열로 반환
     */
    @GetMapping("/members")
    public ResponseEntity<String> getAllMembersAsJson() throws JsonProcessingException {
        List<MemberResponse> members = memberService.getAllMembers();
        String json = jsonProcessingService.toJson(members);
        return ResponseEntity.ok(json);
    }
    
    /**
     * JSON 문자열을 받아서 Map으로 변환 후 반환
     */
    @PostMapping("/parse-to-map")
    public ResponseEntity<Map<String, Object>> parseJsonToMap(@RequestBody String json) throws JsonProcessingException {
        Map<String, Object> map = jsonProcessingService.fromJsonToMap(json);
        return ResponseEntity.ok(map);
    }
    
    /**
     * JSON 문자열을 받아서 JsonNode로 파싱하여 특정 필드 값 반환
     */
    @PostMapping("/extract-field")
    public ResponseEntity<String> extractFieldFromJson(
            @RequestBody String json, 
            @RequestParam String fieldName) throws JsonProcessingException {
        
        JsonNode jsonNode = jsonProcessingService.fromJsonToJsonNode(json);
        JsonNode fieldNode = jsonNode.get(fieldName);
        
        if (fieldNode != null) {
            return ResponseEntity.ok(fieldNode.asText());
        } else {
            return ResponseEntity.ok("필드를 찾을 수 없습니다: " + fieldName);
        }
    }
    
    /**
     * 복잡한 API 응답 형태의 JSON을 처리하는 예시
     */
    @PostMapping("/process-api-response")
    public ResponseEntity<List<MemberResponse>> processApiResponse(@RequestBody String apiResponseJson) throws JsonProcessingException {
        List<MemberResponse> members = jsonProcessingService.processApiResponse(apiResponseJson);
        return ResponseEntity.ok(members);
    }
    
    /**
     * JSON 변환 예시를 위한 샘플 API 응답 생성
     */
    @GetMapping("/sample-api-response")
    public ResponseEntity<String> getSampleApiResponse() throws JsonProcessingException {
        List<MemberResponse> members = memberService.getAllMembers();
        
        // API 응답 형태로 감싸기
        Map<String, Object> apiResponse = Map.of(
            "success", true,
            "message", "데이터 조회 성공",
            "data", members,
            "timestamp", System.currentTimeMillis()
        );
        
        String json = jsonProcessingService.toJson(apiResponse);
        return ResponseEntity.ok(json);
    }
}
