package com.example.schoolendserver.equipment.entity;

import com.example.schoolendserver.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "equipment")
@SQLRestriction("deleted = false")
public class Equipment extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EquipmentStatus status;

    @Column(length = 500)
    private String description;

    @Column(length = 255)
    private String imageUrl;

    @Column(nullable = false)
    private Boolean deleted = false;

    @Column
    private LocalDateTime deletedAt;

    @Builder
    public Equipment(String name, Category category, EquipmentStatus status, String description, String imageUrl) {
        this.name = name;
        this.category = category;
        this.status = status != null ? status : EquipmentStatus.AVAILABLE;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public void updateInfo(String name, Category category, String description, String imageUrl) {
        if (name != null) this.name = name;
        if (category != null) this.category = category;
        if (description != null) this.description = description;
        if (imageUrl != null) this.imageUrl = imageUrl;
    }

    public void updateStatus(EquipmentStatus status) {
        this.status = status;
    }

    public void delete() {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
    }
}
