package com.example.schoolendserver.equipment.service;

import com.example.schoolendserver.equipment.dto.*;
import com.example.schoolendserver.equipment.entity.EquipmentStatus;

import java.util.List;

public interface EquipmentService {

    EquipmentResponse createEquipment(EquipmentCreateRequest request);

    List<EquipmentResponse> getAllEquipments();

    EquipmentResponse getEquipmentById(Long id);

    EquipmentResponse updateEquipment(Long id, EquipmentUpdateRequest request);

    void deleteEquipment(Long id);

    List<EquipmentResponse> searchAvailableEquipments(EquipmentSearchCondition condition);

    EquipmentResponse updateEquipmentStatus(Long id, EquipmentStatus status);
}