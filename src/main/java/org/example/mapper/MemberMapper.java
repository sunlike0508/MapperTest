package org.example.mapper;

import org.example.dto.MemberCreateRequest;
import org.example.dto.MemberResponse;
import org.example.entity.Member;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * MapStruct를 이용한 Member 매핑 인터페이스
 * 컴파일 타임에 구현체가 자동 생성됩니다.
 */
@Mapper(componentModel = "spring")
public interface MemberMapper {
    
    MemberMapper INSTANCE = Mappers.getMapper(MemberMapper.class);
    
    /**
     * Entity -> Response DTO 변환
     */
    MemberResponse toResponse(Member member);
    
    /**
     * Entity 리스트 -> Response DTO 리스트 변환
     */
    List<MemberResponse> toResponseList(List<Member> members);
    
    /**
     * CreateRequest DTO -> Entity 변환
     * ID는 새로 생성되므로 무시
     */
    @Mapping(target = "id", ignore = true)
    Member toEntity(MemberCreateRequest request);
    
    /**
     * Response DTO -> Entity 변환
     * 기존 엔티티 수정시 사용
     */
    Member toEntity(MemberResponse response);
}
