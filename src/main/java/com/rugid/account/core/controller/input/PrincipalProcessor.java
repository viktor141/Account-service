package com.rugid.account.core.controller.input;

import com.rugid.account.dto.input.jwt.AccountDetails;
import com.rugid.account.exception.InvalidPrincipalException;
import org.springframework.lang.Nullable;

public class PrincipalProcessor {
    static Long getId(@Nullable Object principal) throws InvalidPrincipalException {
        if (principal == null) {
            throw new InvalidPrincipalException("Principal cannot be null");
        }
        try {
            return ((AccountDetails) principal).getId();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Principal object must be a long or int");
        }
    }
}
