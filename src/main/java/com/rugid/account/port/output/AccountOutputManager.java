package com.rugid.account.port.output;

import com.rugid.account.core.entity.Account;

import java.util.List;

public interface AccountOutputManager {

    Account getById(Long userId);

    Account save(Account account);

    List<Account> getAll();
    List<Account> getAllByIds(List<Long> ids);

    Account getByPhoneNumber(String phoneNumber);

    void delete(Long id);

    boolean exist(Long id);
}
