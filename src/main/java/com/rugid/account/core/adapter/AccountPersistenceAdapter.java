package com.rugid.account.core.adapter;

import com.rugid.account.core.entity.Account;
import com.rugid.account.core.repository.AccountRepository;
import com.rugid.account.exception.EntityNotFoundException;
import com.rugid.account.port.output.AccountOutputManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;

public class AccountPersistenceAdapter implements AccountOutputManager {

    private final AccountRepository repository;

    public AccountPersistenceAdapter(AccountRepository repository) {
        this.repository = repository;
    }

    @Override
    @Cacheable(value = "accounts", key = "#userId", unless = "#result == null")
    public Account getById(Long userId) {
        return repository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }

    @Override
    @CacheEvict(value = "accounts", key = "#account.id")
    public Account save(Account account) {
        return repository.save(account);
    }

    @Override
    @Cacheable(value = "accounts", key = "'all'", unless = "#result == null || #result.isEmpty()")
    public List<Account> getAll() {
        return repository.findAll();
    }

    @Override
    @Cacheable(value = "accounts", key = "#ids.toString()", unless = "#result == null || #result.isEmpty()")
    public List<Account> getAllByIds(List<Long> ids) {
        return repository.findByIdIn(ids);
    }

    @Override
    @Cacheable(value = "accounts", key = "'phone:' + #phoneNumber", unless = "#result == null")
    public Account getByPhoneNumber(String phoneNumber) {
        return repository.findByPhoneNumber(phoneNumber).orElseThrow(
                () -> new EntityNotFoundException(String.format(
                        "Account with phone number %s not found",
                        phoneNumber))
        );
    }

    @Override
    @CacheEvict(value = "accounts", key = "#id")
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    @Cacheable(value = "accounts", key = "'exists:' + #id")
    public boolean exist(Long id) {
        return repository.existsById(id);
    }
}
