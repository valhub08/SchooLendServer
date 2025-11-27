package com.example.schoolendserver.member.dto;

import com.example.schoolendserver.member.entity.MemberRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "회원 가입 요청")
public class MemberCreateRequest {

    @NotBlank(message = "학번은 필수입니다.")
    @Schema(description = "학번", example = "20240101")
    private String studentId;

    @NotBlank(message = "비밀번호는 필수입니다.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$",
             message = "비밀번호는 최소 8자 이상, 영문과 숫자를 포함해야 합니다.")
    @Schema(description = "비밀번호", example = "password123")
    private String password;

    @NotBlank(message = "이름은 필수입니다.")
    @Schema(description = "이름", example = "홍길동")
    private String name;

    @NotBlank(message = "이메일은 필수입니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    @Schema(description = "이메일", example = "hong@example.com")
    private String email;

    @Pattern(regexp = "^01[0-9]-?[0-9]{3,4}-?[0-9]{4}$", message = "올바른 전화번호 형식이 아닙니다.")
    @Schema(description = "전화번호", example = "010-1234-5678")
    private String phone;

    @Schema(description = "역할", example = "STUDENT")
    private MemberRole role;
}
