package org.example;

import org.example.entity.Member;
import org.example.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
public class MemberControllerTest {
    
    @Autowired
    private MemberRepository memberRepository;
    
    @Test
    public void testMemberCreation() {
        // Given
        Member member = new Member("테스트 유저", "test@example.com", 25);
        
        // When
        Member savedMember = memberRepository.save(member);
        
        // Then
        assertNotNull(savedMember.getId());
        assertEquals("테스트 유저", savedMember.getName());
        assertEquals("test@example.com", savedMember.getEmail());
        assertEquals(25, savedMember.getAge());
    }
    
    @Test
    public void testFindByEmail() {
        // Given
        Member member = new Member("테스트 유저2", "test2@example.com", 30);
        memberRepository.save(member);
        
        // When
        Member foundMember = memberRepository.findByEmail("test2@example.com").orElse(null);
        
        // Then
        assertNotNull(foundMember);
        assertEquals("테스트 유저2", foundMember.getName());
    }
}
