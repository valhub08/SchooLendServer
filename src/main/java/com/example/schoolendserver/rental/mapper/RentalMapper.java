package com.example.schoolendserver.rental.mapper;

import com.example.schoolendserver.rental.dto.RentalResponse;
import com.example.schoolendserver.rental.entity.Rental;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RentalMapper {

    @Mapping(source = "member.studentId", target = "studentId")
    @Mapping(source = "member.name", target = "memberName")
    @Mapping(source = "equipment.id", target = "equipmentId")
    @Mapping(source = "equipment.name", target = "equipmentName")
    RentalResponse toResponse(Rental rental);

    List<RentalResponse> toResponseList(List<Rental> rentals);
}
