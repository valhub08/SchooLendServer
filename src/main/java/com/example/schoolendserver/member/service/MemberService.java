package com.example.schoolendserver.member.service;

import com.example.schoolendserver.member.dto.MemberCreateRequest;
import com.example.schoolendserver.member.dto.MemberResponse;
import com.example.schoolendserver.member.dto.MemberUpdateRequest;

import java.util.List;

public interface MemberService {

    MemberResponse createMember(MemberCreateRequest request);

    List<MemberResponse> getAllMembers();

    MemberResponse getMemberByStudentId(String studentId);

    MemberResponse updateMember(String studentId, MemberUpdateRequest request);

    void deleteMember(String studentId);
}
