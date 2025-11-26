package com.example.schoolendserver.equipment.dto;

import com.example.schoolendserver.equipment.entity.Category;
import com.example.schoolendserver.equipment.entity.EquipmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "장비 등록 요청")
public class EquipmentCreateRequest {

    @NotBlank(message = "장비명은 필수입니다.")
    @Schema(description = "장비명", example = "Canon EOS R5")
    private String name;

    @NotNull(message = "카테고리는 필수입니다.")
    @Schema(description = "카테고리", example = "CAMERA")
    private Category category;

    @Schema(description = "상태", example = "AVAILABLE")
    private EquipmentStatus status;

    @Schema(description = "상세 설명", example = "4500만 화소 풀프레임 미러리스 카메라")
    private String description;

    @Schema(description = "이미지 URL", example = "https://example.com/camera.jpg")
    private String imageUrl;
}
