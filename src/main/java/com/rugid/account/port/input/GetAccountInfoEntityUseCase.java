package com.rugid.account.port.input;

import com.rugid.account.core.entity.Account;

public interface GetAccountInfoEntityUseCase {
    Account getByPhoneNumber(String phoneNumber);

    Account getById(Long id);
}
