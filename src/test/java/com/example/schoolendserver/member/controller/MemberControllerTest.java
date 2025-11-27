package com.example.schoolendserver.member.controller;

import com.example.schoolendserver.member.dto.MemberCreateRequest;
import com.example.schoolendserver.member.entity.MemberRole;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("MemberController 테스트")
class MemberControllerTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithMockUser
    @DisplayName("회원 가입 성공")
    void createMember_Success() throws Exception {
        // given
        MemberCreateRequest request = new MemberCreateRequest();
        request.setStudentId("20240001");
        request.setPassword("password123");
        request.setName("테스트회원");
        request.setEmail("test@example.com");
        request.setPhone("010-1234-5678");
        request.setRole(MemberRole.STUDENT);

        // when & then
        mockMvc.perform(post("/api/members")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.studentId").value("20240001"))
                .andExpect(jsonPath("$.data.name").value("테스트회원"))
                .andExpect(jsonPath("$.message").value("회원 가입이 완료되었습니다."));
    }

    @Test
    @WithMockUser
    @DisplayName("회원 목록 조회")
    void getAllMembers() throws Exception {
        // when & then
        mockMvc.perform(get("/api/members")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @WithMockUser
    @DisplayName("회원 가입 실패 - 유효성 검증 (학번 누락)")
    void createMember_ValidationFail_StudentIdMissing() throws Exception {
        // given
        MemberCreateRequest request = new MemberCreateRequest();
        // studentId를 설정하지 않음
        request.setPassword("password123");
        request.setName("테스트회원");
        request.setEmail("test@example.com");
        request.setRole(MemberRole.STUDENT);

        // when & then
        mockMvc.perform(post("/api/members")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    @DisplayName("회원 가입 실패 - 유효성 검증 (이메일 형식)")
    void createMember_ValidationFail_InvalidEmail() throws Exception {
        // given
        MemberCreateRequest request = new MemberCreateRequest();
        request.setStudentId("20240001");
        request.setPassword("password123");
        request.setName("테스트회원");
        request.setEmail("invalid-email"); // 잘못된 이메일 형식
        request.setRole(MemberRole.STUDENT);

        // when & then
        mockMvc.perform(post("/api/members")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    @DisplayName("회원 가입 실패 - 중복 학번")
    void createMember_DuplicateStudentId() throws Exception {
        // given - 먼저 회원 생성
        MemberCreateRequest firstRequest = new MemberCreateRequest();
        firstRequest.setStudentId("20240001");
        firstRequest.setPassword("password123");
        firstRequest.setName("첫번째회원");
        firstRequest.setEmail("first@example.com");
        firstRequest.setPhone("010-1111-1111");
        firstRequest.setRole(MemberRole.STUDENT);

        mockMvc.perform(post("/api/members")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(firstRequest)));

        // when & then - 같은 학번으로 다시 생성 시도
        MemberCreateRequest duplicateRequest = new MemberCreateRequest();
        duplicateRequest.setStudentId("20240001"); // 중복 학번
        duplicateRequest.setPassword("password456");
        duplicateRequest.setName("두번째회원");
        duplicateRequest.setEmail("second@example.com");
        duplicateRequest.setPhone("010-2222-2222");
        duplicateRequest.setRole(MemberRole.STUDENT);

        mockMvc.perform(post("/api/members")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }
}
