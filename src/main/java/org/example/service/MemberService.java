package org.example.service;

import org.example.dto.MemberCreateRequest;
import org.example.dto.MemberResponse;
import org.example.entity.Member;
import org.example.mapper.MemberMapper;
import org.example.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MemberService {
    
    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;
    
    public MemberService(MemberRepository memberRepository, MemberMapper memberMapper) {
        this.memberRepository = memberRepository;
        this.memberMapper = memberMapper;
    }
    
    @Transactional
    public MemberResponse createMember(MemberCreateRequest request) {
        // 이메일 중복 체크
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("이미 존재하는 이메일입니다: " + request.getEmail());
        }
        
        // MapStruct를 사용한 DTO -> Entity 변환
        Member member = memberMapper.toEntity(request);
        Member savedMember = memberRepository.save(member);
        
        // MapStruct를 사용한 Entity -> DTO 변환
        return memberMapper.toResponse(savedMember);
    }
    
    public List<MemberResponse> getAllMembers() {
        List<Member> members = memberRepository.findAll();
        // MapStruct를 사용한 Entity 리스트 -> DTO 리스트 변환
        return memberMapper.toResponseList(members);
    }
    
    public MemberResponse getMemberById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("회원을 찾을 수 없습니다. ID: " + id));
        
        // MapStruct를 사용한 Entity -> DTO 변환
        return memberMapper.toResponse(member);
    }
    
    public MemberResponse getMemberByEmail(String email) {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("회원을 찾을 수 없습니다. Email: " + email));
        
        // MapStruct를 사용한 Entity -> DTO 변환
        return memberMapper.toResponse(member);
    }
}
