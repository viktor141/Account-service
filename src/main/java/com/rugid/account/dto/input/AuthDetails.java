package com.rugid.account.dto.input;

import com.rugid.account.core.entity.Status;

public record AuthDetails(Long id, String phoneNumber, Status status) {
}
