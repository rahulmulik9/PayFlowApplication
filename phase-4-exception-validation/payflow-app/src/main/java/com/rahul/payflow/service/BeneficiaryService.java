package com.rahul.payflow.service;

import com.rahul.payflow.dto.BeneficiaryRequest;
import com.rahul.payflow.dto.BeneficiaryResponse;
import com.rahul.payflow.entity.Beneficiary;
import com.rahul.payflow.entity.User;
import com.rahul.payflow.entity.Wallet;
import com.rahul.payflow.exception.AccountClosedException;
import com.rahul.payflow.exception.RequestRefusedException;
import com.rahul.payflow.exception.UserNotFoundException;
import com.rahul.payflow.exception.WalletNotFoundException;
import com.rahul.payflow.repository.BeneficiaryRepository;
import com.rahul.payflow.repository.UserRepository;
import com.rahul.payflow.repository.WalletRepository;
import com.rahul.payflow.security.OwnershipChecker;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final OwnershipChecker ownershipChecker;

    @Transactional
    public BeneficiaryResponse add(String myEmail, BeneficiaryRequest request) {
        User me = findUser(myEmail);
        User person = findUser(request.email().trim().toLowerCase(Locale.ROOT));

        if (person.getId().equals(me.getId())) {
            throw new RequestRefusedException(HttpStatus.UNPROCESSABLE_CONTENT, "You cannot save yourself");
        }
        if (!person.isActive()) {
            throw new AccountClosedException();
        }

        Wallet wallet = walletRepository.findByUserId(person.getId())
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found"));
        if (beneficiaryRepository.existsByUserIdAndWalletId(me.getId(), wallet.getId())) {
            throw new RequestRefusedException(HttpStatus.CONFLICT, "This person is already saved");
        }

        Beneficiary beneficiary = beneficiaryRepository.save(Beneficiary.builder()
                .user(me)
                .wallet(wallet)
                .nickname(request.nickname().trim())
                .build());
        return BeneficiaryResponse.from(beneficiary);
    }

    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getMyList(String myEmail) {
        User me = findUser(myEmail);
        return beneficiaryRepository.findByUserId(me.getId()).stream()
                .map(BeneficiaryResponse::from)
                .toList();
    }

    @Transactional
    public void remove(Long id) {
        Beneficiary beneficiary = beneficiaryRepository.findById(id)
                .orElseThrow(() -> new RequestRefusedException(HttpStatus.NOT_FOUND, "Payee not found: " + id));
        ownershipChecker.checkOwner(beneficiary.getUser()); // is it in my list?
        beneficiaryRepository.delete(beneficiary);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}