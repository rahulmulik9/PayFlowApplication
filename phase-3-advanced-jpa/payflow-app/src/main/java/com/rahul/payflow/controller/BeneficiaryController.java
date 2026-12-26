package com.rahul.payflow.controller;

import com.rahul.payflow.dto.BeneficiaryRequest;
import com.rahul.payflow.dto.BeneficiaryResponse;
import com.rahul.payflow.service.BeneficiaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    // principal = the logged-in user, taken from the token
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BeneficiaryResponse add(Principal principal, @Valid @RequestBody BeneficiaryRequest request) {
        return beneficiaryService.add(principal.getName(), request);
    }

    @GetMapping
    public List<BeneficiaryResponse> getMyList(Principal principal) {
        return beneficiaryService.getMyList(principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long id) {
        beneficiaryService.remove(id);
    }
}