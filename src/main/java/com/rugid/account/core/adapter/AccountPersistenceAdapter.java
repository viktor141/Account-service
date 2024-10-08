package com.rugid.account.core.adapter;

import com.rugid.account.core.entity.Account;
import com.rugid.account.core.repository.AccountRepository;
import com.rugid.account.exception.EntityNotFoundException;
import com.rugid.account.port.output.AccountOutputManager;

import java.net.URL;
import java.util.List;

public class AccountPersistenceAdapter implements AccountOutputManager {

    private final AccountRepository repository;

    public AccountPersistenceAdapter(AccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public Account getById(Long userId) {
        return repository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }

    @Override
    public Account save(Account account) {
        return repository.save(account);
    }

    @Override
    public List<Account> getAll() {
        return repository.findAll();
    }

    @Override
    public List<Account> getAllByIds(List<Long> ids) {
        return repository.findByIdIn(ids);
    }

    @Override
    public Account getByPhoneNumber(String phoneNumber) {
        return repository.findByPhoneNumber(phoneNumber).orElseThrow(
                () -> new EntityNotFoundException(String.format(
                        "Account with phone number %s not found",
                        phoneNumber))
        );
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean exist(Long id) {
        return repository.existsById(id);
    }
}
