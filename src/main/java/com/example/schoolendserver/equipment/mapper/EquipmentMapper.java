package com.example.schoolendserver.equipment.mapper;

import com.example.schoolendserver.equipment.dto.EquipmentCreateRequest;
import com.example.schoolendserver.equipment.dto.EquipmentResponse;
import com.example.schoolendserver.equipment.entity.Equipment;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EquipmentMapper {

    Equipment toEntity(EquipmentCreateRequest request);

    EquipmentResponse toResponse(Equipment equipment);

    List<EquipmentResponse> toResponseList(List<Equipment> equipments);
}