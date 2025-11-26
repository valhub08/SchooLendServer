package com.example.schoolendserver.equipment.dto;

import com.example.schoolendserver.equipment.entity.Category;
import com.example.schoolendserver.equipment.entity.EquipmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "장비 응답")
public class EquipmentResponse {

    @Schema(description = "장비 ID", example = "1")
    private Long id;

    @Schema(description = "장비명", example = "Canon EOS R5")
    private String name;

    @Schema(description = "카테고리", example = "CAMERA")
    private Category category;

    @Schema(description = "상태", example = "AVAILABLE")
    private EquipmentStatus status;

    @Schema(description = "상세 설명", example = "4500만 화소 풀프레임 미러리스 카메라")
    private String description;

    @Schema(description = "이미지 URL", example = "https://example.com/camera.jpg")
    private String imageUrl;

    @Schema(description = "생성일시")
    private LocalDateTime createdAt;

    @Schema(description = "수정일시")
    private LocalDateTime updatedAt;
}