package com.example.schoolendserver.member.service;

import com.example.schoolendserver.global.exception.BusinessException;
import com.example.schoolendserver.global.exception.ErrorCode;
import com.example.schoolendserver.member.dto.MemberCreateRequest;
import com.example.schoolendserver.member.dto.MemberResponse;
import com.example.schoolendserver.member.dto.MemberUpdateRequest;
import com.example.schoolendserver.member.entity.Member;
import com.example.schoolendserver.member.mapper.MemberMapper;
import com.example.schoolendserver.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public MemberResponse createMember(MemberCreateRequest request) {
        // 학번 중복 체크
        if (memberRepository.existsByStudentId(request.getStudentId())) {
            throw new BusinessException(ErrorCode.DUPLICATE_STUDENT_ID);
        }

        // 비밀번호 암호화
        Member member = memberMapper.toEntity(request);
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        member = Member.builder()
                .studentId(member.getStudentId())
                .password(encodedPassword)
                .name(member.getName())
                .email(member.getEmail())
                .phone(member.getPhone())
                .role(member.getRole())
                .build();

        Member savedMember = memberRepository.save(member);
        log.info("회원 가입 완료: {}", savedMember.getStudentId());

        return memberMapper.toResponse(savedMember);
    }

    @Override
    public List<MemberResponse> getAllMembers() {
        List<Member> members = memberRepository.findAll();
        return memberMapper.toResponseList(members);
    }

    @Override
    public MemberResponse getMemberByStudentId(String studentId) {
        Member member = memberRepository.findByStudentId(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        return memberMapper.toResponse(member);
    }

    @Override
    @Transactional
    public MemberResponse updateMember(String studentId, MemberUpdateRequest request) {
        Member member = memberRepository.findByStudentId(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        member.updateInfo(request.getName(), request.getEmail(), request.getPhone());
        log.info("회원 정보 수정 완료: {}", member.getStudentId());

        return memberMapper.toResponse(member);
    }

    @Override
    @Transactional
    public void deleteMember(String studentId) {
        Member member = memberRepository.findByStudentId(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        member.delete();
        log.info("회원 탈퇴 완료 (소프트 삭제): {}", member.getStudentId());
    }
}
