package com.example.schoolendserver.rental.service;

import com.example.schoolendserver.rental.dto.RentalCreateRequest;
import com.example.schoolendserver.rental.dto.RentalResponse;

import java.util.List;

public interface RentalService {

    RentalResponse createRental(RentalCreateRequest request);

    List<RentalResponse> getAllRentals();

    RentalResponse getRentalById(Long id);

    RentalResponse processPickup(Long id);

    RentalResponse processReturn(Long id);

    void cancelRental(Long id);

    List<RentalResponse> getRentalsByStudentId(String studentId);

    List<RentalResponse> getOverdueRentals();
}
