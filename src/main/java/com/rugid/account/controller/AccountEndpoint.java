package com.rugid.account.controller;

import com.google.common.io.Files;
import com.rugid.account.dto.input.ChangeAvatarRequest;
import com.rugid.account.dto.output.AccountResponse;
import com.rugid.account.port.input.ChangeAccountInfoUseCase;
import com.rugid.account.port.input.DeleteAccountEntityUseCase;
import com.rugid.account.port.input.GetAccountInfoEntityUseCase;
import com.rugid.account.validation.Patterns;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MimeTypeUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;

import static com.rugid.account.controller.PrincipalProcessor.getId;

@RestController
@RequestMapping(value = "/account", produces = MimeTypeUtils.APPLICATION_JSON_VALUE)
@Transactional
@Validated
public class AccountEndpoint {

    private final ChangeAccountInfoUseCase changeAccountInfoUseCase;
    private final GetAccountInfoEntityUseCase getAccountInfoUseCase;
    private final DeleteAccountEntityUseCase deleteAccountUseCase;

    protected AccountEndpoint(
            ChangeAccountInfoUseCase changeAccountInfoUseCase,
            GetAccountInfoEntityUseCase getAccountInfoUseCase,
            DeleteAccountEntityUseCase deleteAccountUseCase) {
        this.changeAccountInfoUseCase = changeAccountInfoUseCase;
        this.getAccountInfoUseCase = getAccountInfoUseCase;
        this.deleteAccountUseCase = deleteAccountUseCase;
    }

    @PreAuthorize("hasAuthority('SCOPE_PROFILE:MODIFY_BASIC') and authentication.principal.isEnabled()")
    @PatchMapping("/name")
    public ResponseEntity<Void> changeName(
            @RequestParam(name = "name") @Size(max = 50, min = 1) @Pattern(regexp = Patterns.USERNAME) String name,
            @AuthenticationPrincipal Object principal) {
        changeAccountInfoUseCase.changeName(getId(principal), name);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAuthority('SCOPE_PROFILE:MODIFY_BASIC') and authentication.principal.isEnabled()")
    @PatchMapping("/surname")
    public ResponseEntity<Void> changeSurname(
            @RequestParam(name = "surname") @Size(max = 50, min = 1) @Pattern(regexp = Patterns.USERNAME) String surname,
            @AuthenticationPrincipal Object principal) {
        changeAccountInfoUseCase.changeSurname(getId(principal), surname);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<AccountResponse> getAccount(@AuthenticationPrincipal Object principal) {
        return ResponseEntity.ok(AccountResponse.create(getAccountInfoUseCase.getById(getId(principal))));
    }

    @PreAuthorize("hasAuthority('SCOPE_PROFILE:MODIFY_BASIC') and authentication.principal.isEnabled()")
    @PatchMapping(path = "/avatar", consumes = {"multipart/form-data"})
    public ResponseEntity<Void> changeProfilePicture(
            @RequestParam(name = "url", required = false) URL picture,
            @ModelAttribute @RequestBody(required = false) ChangeAvatarRequest requestBody,
            @AuthenticationPrincipal Object principal) throws Exception {
        if (requestBody == null && picture == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if (requestBody != null && requestBody.file() != null && !requestBody.file().isEmpty()) {
            changeAccountInfoUseCase.changeProfilePicture(
                    getId(principal),
                    requestBody.file().getInputStream(),
                    Files.getFileExtension(
                            Objects.requireNonNull(
                                    requestBody.file()
                                            .getOriginalFilename(),
                                    "Must provide file with name including extension")));
        } else {
            changeAccountInfoUseCase.changeProfilePicture(getId(principal), picture);
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PreAuthorize("hasAuthority('SCOPE_PROFILE:MODIFY_BASIC') and authentication.principal.isEnabled()")
    @PatchMapping("/email")
    public ResponseEntity<Void> changeEmail(
            @RequestParam @Pattern(regexp = Patterns.EMAIL) String email,
            @AuthenticationPrincipal Object principal) {
        changeAccountInfoUseCase.changeEmail(getId(principal), email);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PreAuthorize("hasAuthority('SCOPE_PROFILE:MODIFY_BASIC') and authentication.principal.isEnabled()")
    @PatchMapping("/birth")
    public ResponseEntity<Void> changeDateOfBirth(
            @RequestParam("dateOfBirth") String dateOfBirthAsString,
            @AuthenticationPrincipal Object principal) {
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

    @PreAuthorize("hasAuthority('ROLE_ADMIN') and authentication.principal.isEnabled()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        deleteAccountUseCase.delete(id);
        return ResponseEntity.ok().build();
    }

}

