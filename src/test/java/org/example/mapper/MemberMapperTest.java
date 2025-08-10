package org.example.mapper;

import org.example.dto.MemberCreateRequest;
import org.example.dto.MemberResponse;
import org.example.entity.Member;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MapStruct 매퍼 기능 테스트
 */
class MemberMapperTest {
    
    private final MemberMapper memberMapper = MemberMapper.INSTANCE;
    
    @Test
    @DisplayName("Entity를 Response DTO로 변환")
    void testEntityToResponse() {
        // given
        Member member = new Member("홍길동", "hong@example.com", 25);
        member.setId(1L);
        
        // when
        MemberResponse response = memberMapper.toResponse(member);
        
        // then
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("홍길동", response.getName());
        assertEquals("hong@example.com", response.getEmail());
        assertEquals(25, response.getAge());
    }
    
    @Test
    @DisplayName("CreateRequest DTO를 Entity로 변환")
    void testCreateRequestToEntity() {
        // given
        MemberCreateRequest request = new MemberCreateRequest("김철수", "kim@example.com", 30);
        
        // when
        Member member = memberMapper.toEntity(request);
        
        // then
        assertNotNull(member);
        assertNull(member.getId()); // ID는 ignore 되어야 함
        assertEquals("김철수", member.getName());
        assertEquals("kim@example.com", member.getEmail());
        assertEquals(30, member.getAge());
    }
    
    @Test
    @DisplayName("Response DTO를 Entity로 변환")
    void testResponseToEntity() {
        // given
        MemberResponse response = new MemberResponse(2L, "이영희", "lee@example.com", 28);
        
        // when
        Member member = memberMapper.toEntity(response);
        
        // then
        assertNotNull(member);
        assertEquals(2L, member.getId());
        assertEquals("이영희", member.getName());
        assertEquals("lee@example.com", member.getEmail());
        assertEquals(28, member.getAge());
    }
    
    @Test
    @DisplayName("Entity 리스트를 Response DTO 리스트로 변환")
    void testEntityListToResponseList() {
        // given
        Member member1 = new Member("홍길동", "hong@example.com", 25);
        member1.setId(1L);
        
        Member member2 = new Member("김철수", "kim@example.com", 30);
        member2.setId(2L);
        
        List<Member> members = Arrays.asList(member1, member2);
        
        // when
        List<MemberResponse> responses = memberMapper.toResponseList(members);
        
        // then
        assertNotNull(responses);
        assertEquals(2, responses.size());
        
        MemberResponse response1 = responses.get(0);
        assertEquals(1L, response1.getId());
        assertEquals("홍길동", response1.getName());
        assertEquals("hong@example.com", response1.getEmail());
        assertEquals(25, response1.getAge());
        
        MemberResponse response2 = responses.get(1);
        assertEquals(2L, response2.getId());
        assertEquals("김철수", response2.getName());
        assertEquals("kim@example.com", response2.getEmail());
        assertEquals(30, response2.getAge());
    }
    
    @Test
    @DisplayName("null 값 처리 테스트")
    void testNullValueHandling() {
        // given
        Member nullMember = null;
        MemberCreateRequest nullRequest = null;
        
        // when & then
        assertNull(memberMapper.toResponse(nullMember));
        assertNull(memberMapper.toEntity(nullRequest));
    }
    
    @Test
    @DisplayName("빈 리스트 처리 테스트")
    void testEmptyListHandling() {
        // given
        List<Member> emptyList = Arrays.asList();
        
        // when
        List<MemberResponse> result = memberMapper.toResponseList(emptyList);
        
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
