package org.example.performance;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.MemberCreateRequest;
import org.example.dto.MemberResponse;
import org.example.entity.Member;
import org.example.mapper.MemberMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.ArrayList;
import java.util.List;

/**
 * MapStruct vs ObjectMapper 성능 비교 테스트
 */
@SpringBootTest
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class MappingPerformanceTest {
    
    private MemberMapper memberMapper = MemberMapper.INSTANCE;
    private ObjectMapper objectMapper = new ObjectMapper();
    
    private List<Member> testMembers;
    private List<String> testJsonStrings;
    private final int TEST_SIZE = 100000;
    
    @BeforeEach
    void setUp() throws JsonProcessingException {
        // 테스트용 Member 객체들 생성
        testMembers = new ArrayList<>();
        testJsonStrings = new ArrayList<>();
        
        for (int i = 0; i < TEST_SIZE; i++) {
            Member member = new Member("User" + i, "user" + i + "@example.com", 20 + (i % 50));
            member.setId((long) i);
            testMembers.add(member);
            
            // JSON 문자열도 미리 생성
            MemberResponse response = new MemberResponse(member);
            testJsonStrings.add(objectMapper.writeValueAsString(response));
        }
        
        System.out.println("테스트 데이터 준비 완료: " + TEST_SIZE + "개");
    }
    
    @Test
    @DisplayName("MapStruct vs 수동 변환 성능 비교 - Entity to DTO")
    void compareEntityToDtoPerformance() {
        System.out.println("\n=== Entity -> DTO 변환 성능 비교 ===");
        
        // 1. MapStruct 사용
        long mapStructStart = System.nanoTime();
        for (Member member : testMembers) {
            MemberResponse response = memberMapper.toResponse(member);
        }
        long mapStructTime = System.nanoTime() - mapStructStart;
        
        // 2. 수동 변환 (기존 방식)
        long manualStart = System.nanoTime();
        for (Member member : testMembers) {
            MemberResponse response = new MemberResponse(member);
        }
        long manualTime = System.nanoTime() - manualStart;
        
        printResults("Entity -> DTO", mapStructTime, manualTime, "MapStruct", "수동변환");
    }
    
    @Test
    @DisplayName("MapStruct vs ObjectMapper 성능 비교 - JSON to DTO")
    void compareJsonToDtoPerformance() throws JsonProcessingException {
        System.out.println("\n=== JSON -> DTO 변환 성능 비교 ===");
        
        // 1. ObjectMapper 사용
        long objectMapperStart = System.nanoTime();
        for (String json : testJsonStrings) {
            MemberResponse response = objectMapper.readValue(json, MemberResponse.class);
        }
        long objectMapperTime = System.nanoTime() - objectMapperStart;
        
        // 2. JSON을 먼저 DTO로 변환한 후 MapStruct로 Entity 변환 (참고용)
        List<MemberResponse> dtoList = new ArrayList<>();
        for (String json : testJsonStrings) {
            dtoList.add(objectMapper.readValue(json, MemberResponse.class));
        }
        
        long mapStructStart = System.nanoTime();
        for (MemberResponse dto : dtoList) {
            Member entity = memberMapper.toEntity(dto);
        }
        long mapStructTime = System.nanoTime() - mapStructStart;
        
        System.out.println("ObjectMapper (JSON -> DTO): " + formatTime(objectMapperTime));
        System.out.println("MapStruct (DTO -> Entity): " + formatTime(mapStructTime));
        System.out.println("Total (JSON -> DTO -> Entity): " + formatTime(objectMapperTime + mapStructTime));
    }
    
    @Test
    @DisplayName("리스트 변환 성능 비교")
    void compareListMappingPerformance() {
        System.out.println("\n=== 리스트 변환 성능 비교 ===");
        
        // 1. MapStruct 리스트 변환
        long mapStructStart = System.nanoTime();
        List<MemberResponse> mapStructResult = memberMapper.toResponseList(testMembers);
        long mapStructTime = System.nanoTime() - mapStructStart;
        
        // 2. 스트림 API 사용
        long streamStart = System.nanoTime();
        List<MemberResponse> streamResult = testMembers.stream()
                .map(member -> new MemberResponse(member))
                .toList();
        long streamTime = System.nanoTime() - streamStart;
        
        // 3. 전통적인 for 루프
        long forLoopStart = System.nanoTime();
        List<MemberResponse> forLoopResult = new ArrayList<>();
        for (Member member : testMembers) {
            forLoopResult.add(new MemberResponse(member));
        }
        long forLoopTime = System.nanoTime() - forLoopStart;
        
        System.out.println("MapStruct 리스트 변환: " + formatTime(mapStructTime));
        System.out.println("Stream API: " + formatTime(streamTime));
        System.out.println("For Loop: " + formatTime(forLoopTime));
        
        // 결과 크기 검증
        System.out.println("결과 크기 - MapStruct: " + mapStructResult.size() + 
                          ", Stream: " + streamResult.size() + 
                          ", ForLoop: " + forLoopResult.size());
    }
    
    @Test
    @DisplayName("메모리 사용량 비교")
    void compareMemoryUsage() {
        System.out.println("\n=== 메모리 사용량 비교 ===");
        
        Runtime runtime = Runtime.getRuntime();
        
        // GC 실행
        System.gc();
        long beforeMemory = runtime.totalMemory() - runtime.freeMemory();
        
        // MapStruct 사용
        List<MemberResponse> mapStructResults = new ArrayList<>();
        for (Member member : testMembers) {
            mapStructResults.add(memberMapper.toResponse(member));
        }
        
        long afterMapStructMemory = runtime.totalMemory() - runtime.freeMemory();
        
        // 메모리 정리
        mapStructResults.clear();
        System.gc();
        
        // ObjectMapper 사용 (JSON 변환)
        List<String> jsonResults = new ArrayList<>();
        try {
            for (Member member : testMembers) {
                MemberResponse response = new MemberResponse(member);
                jsonResults.add(objectMapper.writeValueAsString(response));
            }
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        
        long afterObjectMapperMemory = runtime.totalMemory() - runtime.freeMemory();
        
        System.out.println("시작 메모리: " + formatMemory(beforeMemory));
        System.out.println("MapStruct 후 메모리: " + formatMemory(afterMapStructMemory));
        System.out.println("ObjectMapper 후 메모리: " + formatMemory(afterObjectMapperMemory));
        System.out.println("MapStruct 메모리 증가: " + formatMemory(afterMapStructMemory - beforeMemory));
        System.out.println("ObjectMapper 메모리 증가: " + formatMemory(afterObjectMapperMemory - beforeMemory));
    }
    
    private void printResults(String testName, long time1, long time2, String method1, String method2) {
        System.out.println(method1 + ": " + formatTime(time1));
        System.out.println(method2 + ": " + formatTime(time2));
        
        double ratio = (double) time2 / time1;
        System.out.printf("%s가 %.2f배 빠름\n", time1 < time2 ? method1 : method2, 
                         time1 < time2 ? ratio : 1/ratio);
    }
    
    private String formatTime(long nanoTime) {
        if (nanoTime < 1_000_000) {
            return String.format("%.2f μs", nanoTime / 1_000.0);
        } else if (nanoTime < 1_000_000_000) {
            return String.format("%.2f ms", nanoTime / 1_000_000.0);
        } else {
            return String.format("%.2f s", nanoTime / 1_000_000_000.0);
        }
    }
    
    private String formatMemory(long bytes) {
        if (bytes < 1024) {
            return bytes + " bytes";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else {
            return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        }
    }
}
