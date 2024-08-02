package com.rugid.account.core.controller.input;

import com.rugid.account.core.entity.Account;
import com.rugid.account.dto.output.AccountResponse;
import com.rugid.account.port.input.ChangeAccountInfoUseCase;
import com.rugid.account.port.input.GetAccountInfoEntityUseCase;
import com.rugid.account.validation.Patterns;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MimeTypeUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;

import static com.rugid.account.core.controller.input.PrincipalProcessor.getId;

@RestController
@RequestMapping(value = "/account", produces = MimeTypeUtils.APPLICATION_JSON_VALUE)
@Transactional
@Validated
public class AccountEndpoint implements AccountEndpointInterface {

    private final ChangeAccountInfoUseCase changeAccountInfoUseCase;
    private final GetAccountInfoEntityUseCase getAccountInfoUseCase;

    protected AccountEndpoint(
            ChangeAccountInfoUseCase changeAccountInfoUseCase,
            GetAccountInfoEntityUseCase getAccountInfoUseCase) {
        this.changeAccountInfoUseCase = changeAccountInfoUseCase;
        this.getAccountInfoUseCase = getAccountInfoUseCase;
    }

    @Override
    @PatchMapping("/name")
    public ResponseEntity<Void> changeName(
            @RequestParam(name = "name") @Size(max = 50, min = 1) @Pattern(regexp = Patterns.USERNAME) String name,
            @AuthenticationPrincipal Account principal) {
        changeAccountInfoUseCase.changeName(getId(principal), name);
        return ResponseEntity.ok().build();
    }

    @Override
    @PatchMapping("/surname")
    public ResponseEntity<Void> changeSurname(
            @RequestParam(name = "surname") @Size(max = 50, min = 1) @Pattern(regexp = Patterns.USERNAME) String surname,
            @AuthenticationPrincipal Account principal) {
        changeAccountInfoUseCase.changeSurname(getId(principal), surname);
        return ResponseEntity.ok().build();
    }

    @Override
    @PatchMapping(path = "/avatar")
    public ResponseEntity<Void> changeProfilePicture(
            @RequestParam(name = "url") URL picture,
            @AuthenticationPrincipal Account principal) {
        changeAccountInfoUseCase.changeProfilePicture(
                getId(principal), picture);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Override
    @PatchMapping("/email")
    public ResponseEntity<Void> changeEmail(
            @RequestParam @Pattern(regexp = Patterns.EMAIL) String email,
            @AuthenticationPrincipal Account principal) {
        changeAccountInfoUseCase.changeEmail(getId(principal), email);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Override
    @PatchMapping("/birth")
    public ResponseEntity<Void> changeDateOfBirth(
            @RequestParam("dateOfBirth") String dateOfBirthAsString,
            @AuthenticationPrincipal Account principal) {
        final Date dateOfBirth;
        try {
            dateOfBirth = new SimpleDateFormat("yyyy-MM-dd").parse(dateOfBirthAsString);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Date must be of format yyyy-MM-dd");
        }
        if (Instant.now().isBefore(dateOfBirth.toInstant())) {
            throw new IllegalArgumentException("Date must point time in the past");
        }
        changeAccountInfoUseCase.changeDateOfBirth(getId(principal), dateOfBirth);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Override
    @GetMapping
    public ResponseEntity<AccountResponse> getAccount(@AuthenticationPrincipal Account principal) {
        return ResponseEntity.ok(AccountResponse.create(getAccountInfoUseCase.getById(getId(principal))));
    }

}

