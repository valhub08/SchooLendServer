package com.example.schoolendserver.equipment.service;

import com.example.schoolendserver.equipment.dto.*;
import com.example.schoolendserver.equipment.entity.Equipment;
import com.example.schoolendserver.equipment.entity.EquipmentStatus;
import com.example.schoolendserver.equipment.mapper.EquipmentMapper;
import com.example.schoolendserver.equipment.repository.EquipmentRepository;
import com.example.schoolendserver.global.exception.BusinessException;
import com.example.schoolendserver.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentMapper equipmentMapper;

    @Override
    @Transactional
    public EquipmentResponse createEquipment(EquipmentCreateRequest request) {
        Equipment equipment = equipmentMapper.toEntity(request);
        Equipment savedEquipment = equipmentRepository.save(equipment);
        log.info("장비 등록 완료: {}", savedEquipment.getName());

        return equipmentMapper.toResponse(savedEquipment);
    }

    @Override
    public List<EquipmentResponse> getAllEquipments() {
        List<Equipment> equipments = equipmentRepository.findAll();
        return equipmentMapper.toResponseList(equipments);
    }

    @Override
    public EquipmentResponse getEquipmentById(Long id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.EQUIPMENT_NOT_FOUND));
        return equipmentMapper.toResponse(equipment);
    }

    @Override
    @Transactional
    public EquipmentResponse updateEquipment(Long id, EquipmentUpdateRequest request) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.EQUIPMENT_NOT_FOUND));

        equipment.updateInfo(request.getName(), request.getCategory(),
                request.getDescription(), request.getImageUrl());
        log.info("장비 정보 수정 완료: {}", equipment.getName());

        return equipmentMapper.toResponse(equipment);
    }

    @Override
    @Transactional
    public void deleteEquipment(Long id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.EQUIPMENT_NOT_FOUND));

        if (equipment.getStatus() == EquipmentStatus.RENTED) {
            throw new BusinessException(ErrorCode.EQUIPMENT_NOT_AVAILABLE, "대여 중인 장비는 삭제할 수 없습니다.");
        }

        equipment.delete();
        log.info("장비 삭제 완료 (소프트 삭제): {}", equipment.getName());
    }

    @Override
    public List<EquipmentResponse> searchAvailableEquipments(EquipmentSearchCondition condition) {
        List<Equipment> equipments;

        if (condition.getStartDate() != null && condition.getEndDate() != null) {
            // 기간 검색
            equipments = equipmentRepository.findAvailableEquipments(
                    condition.getCategory(),
                    condition.getStartDate(),
                    condition.getEndDate()
            );
        } else if (condition.getCategory() != null) {
            // 카테고리만 검색
            equipments = equipmentRepository.findByCategoryAndStatus(
                    condition.getCategory(),
                    EquipmentStatus.AVAILABLE
            );
        } else {
            // 전체 대여 가능 장비
            equipments = equipmentRepository.findByStatus(EquipmentStatus.AVAILABLE);
        }

        return equipmentMapper.toResponseList(equipments);
    }

    @Override
    @Transactional
    public EquipmentResponse updateEquipmentStatus(Long id, EquipmentStatus status) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.EQUIPMENT_NOT_FOUND));

        equipment.updateStatus(status);
        log.info("장비 상태 변경 완료: {} -> {}", equipment.getName(), status);

        return equipmentMapper.toResponse(equipment);
    }
}
