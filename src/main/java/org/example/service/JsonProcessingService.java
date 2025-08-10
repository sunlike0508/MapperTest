package org.example.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.MemberCreateRequest;
import org.example.dto.MemberResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * ObjectMapper를 이용한 JSON 처리 서비스
 */
@Service
public class JsonProcessingService {
    
    private final ObjectMapper objectMapper;
    
    public JsonProcessingService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    /**
     * 객체를 JSON 문자열로 변환
     */
    public String toJson(Object object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }
    
    /**
     * JSON 문자열을 MemberResponse로 변환
     */
    public MemberResponse fromJsonToMemberResponse(String json) throws JsonProcessingException {
        return objectMapper.readValue(json, MemberResponse.class);
    }
    
    /**
     * JSON 문자열을 MemberCreateRequest로 변환
     */
    public MemberCreateRequest fromJsonToMemberCreateRequest(String json) throws JsonProcessingException {
        return objectMapper.readValue(json, MemberCreateRequest.class);
    }
    
    /**
     * JSON 문자열을 MemberResponse 리스트로 변환
     */
    public List<MemberResponse> fromJsonToMemberResponseList(String json) throws JsonProcessingException {
        return objectMapper.readValue(json, new TypeReference<List<MemberResponse>>() {});
    }
    
    /**
     * JSON을 Map으로 변환 (동적 처리)
     */
    public Map<String, Object> fromJsonToMap(String json) throws JsonProcessingException {
        return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
    }
    
    /**
     * JSON을 JsonNode로 변환 (동적 탐색)
     */
    public JsonNode fromJsonToJsonNode(String json) throws JsonProcessingException {
        return objectMapper.readTree(json);
    }
    
    /**
     * 복잡한 JSON API 응답 처리 예시
     */
    public List<MemberResponse> processApiResponse(String apiResponseJson) throws JsonProcessingException {
        JsonNode rootNode = objectMapper.readTree(apiResponseJson);
        
        // API 응답 구조: { "success": true, "data": [...], "message": "OK" }
        JsonNode dataNode = rootNode.get("data");
        
        if (dataNode != null && dataNode.isArray()) {
            return objectMapper.convertValue(dataNode, new TypeReference<List<MemberResponse>>() {});
        }
        
        return List.of();
    }
}
