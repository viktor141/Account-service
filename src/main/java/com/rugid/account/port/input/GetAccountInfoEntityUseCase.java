package com.rugid.account.port.input;

import com.rugid.account.core.entity.Account;

import java.util.List;

public interface GetAccountInfoEntityUseCase {
    Account getByPhoneNumber(String phoneNumber);

    Account getById(Long id);
    List<Account> getAllByIds(List<Long> ids);
    List<Account> getAll();
}
