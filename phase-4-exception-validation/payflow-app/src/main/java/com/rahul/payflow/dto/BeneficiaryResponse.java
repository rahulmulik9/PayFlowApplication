package com.rahul.payflow.dto;

import com.rahul.payflow.entity.Beneficiary;
import com.rahul.payflow.entity.User;

public record BeneficiaryResponse(
        Long id,
        String nickname,
        String fullName,
        String email
) {
    public static BeneficiaryResponse from(Beneficiary beneficiary) {
        User person = beneficiary.getWallet().getUser();
        return new BeneficiaryResponse(
                beneficiary.getId(),
                beneficiary.getNickname(),
                person.getFullName(),
                person.getEmail());
    }
}