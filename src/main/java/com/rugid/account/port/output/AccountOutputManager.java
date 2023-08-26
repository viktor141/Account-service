package com.rugid.account.port.output;

import com.rugid.account.core.entity.Account;

import java.util.List;
import java.util.Optional;

public interface AccountOutputManager {

    Account getById(Long userId);

    void save(Account account);

    List<Account> getAll();

    List<Account> getAll(SearchParametrs parametrs);

    List<Account> getAllByIds(List<Long> ids);

    Optional<Account> getByPhoneNumber(String phoneNumber);

    void delete(Long id);
}
