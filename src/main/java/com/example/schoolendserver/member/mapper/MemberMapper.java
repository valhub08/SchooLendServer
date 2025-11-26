package com.example.schoolendserver.member.mapper;

import com.example.schoolendserver.member.dto.MemberCreateRequest;
import com.example.schoolendserver.member.dto.MemberResponse;
import com.example.schoolendserver.member.entity.Member;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MemberMapper {

    Member toEntity(MemberCreateRequest request);

    MemberResponse toResponse(Member member);

    List<MemberResponse> toResponseList(List<Member> members);
}
