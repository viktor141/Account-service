package com.rugid.account;

import com.rugid.account.core.adapter.AccountPersistenceAdapter;
import com.rugid.account.core.entity.Account;
import com.rugid.account.core.entity.Status;
import com.rugid.account.core.repository.AccountRepository;
import com.rugid.account.core.service.AccountService;
import com.rugid.account.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {AccountService.class, AccountPersistenceAdapter.class})
@Import(ApplicationTestConfiguration.class)
class AccountServiceTest {

    @MockBean
    AccountRepository repository;
    @Autowired
    AccountService service;
    private Account testAccount1, testAccount2;
    private List<Account> accountList;

    @BeforeEach
    void initBefore() {
        testAccount1 = new Account(1L, "+799999999");
        testAccount1.setStatus(Status.ENABLED);
        testAccount1.setName("TestName1");
        testAccount1.setSurname("TestSurname1");
        testAccount1.setEmail("test1@test.test");
        testAccount1.setDateOfBirth(Date.valueOf(LocalDate.now().minusYears(20)));

        testAccount2 = new Account(2L, "+788888888");
        testAccount2.setStatus(Status.BANNED);
        testAccount2.setName("TestName2");
        testAccount2.setSurname("TestSurname2");
        testAccount2.setEmail("test2@test.test");
        testAccount2.setDateOfBirth(Date.valueOf(LocalDate.now().minusYears(20)));

        accountList = List.of(testAccount1, testAccount2);

        Mockito.doReturn(Optional.of(testAccount1)).when(repository).findById(1L);
        Mockito.doReturn(Optional.of(testAccount1)).when(repository).findByPhoneNumber("+799999999");

        Mockito.doReturn(Optional.of(testAccount2)).when(repository).findById(2L);
        Mockito.doReturn(Optional.of(testAccount2)).when(repository).findByPhoneNumber("+788888888");


        Mockito.doReturn(Optional.empty()).when(repository).findById(3L);
        Mockito.doReturn(Optional.empty()).when(repository).findByPhoneNumber("+77777777");


        Mockito.doReturn(accountList).when(repository).findByIdIn(List.of(1L, 2L));
        Mockito.doReturn(List.of(testAccount1)).when(repository).findByIdIn(List.of(1L));

        Mockito.doReturn(accountList).when(repository).findAll();
    }

    @Test
    void getAccountTest() {
        List<Account> accounts = service.getAll();
        assertNotNull(accounts);
        assertEquals(2, accounts.size());
        assertEquals(accountList,accounts);
    }

    @Test
    void getAccountsByIdsTest() {
        List<Account> accounts = service.getAllByIds(List.of(1L, 2L));
        assertNotNull(accounts);
        assertEquals(2, accounts.size());

        List<Account> accounts1 = service.getAllByIds(List.of(1L));
        assertNotNull(accounts1);
        assertEquals(1, accounts1.size());
        assertEquals(testAccount1, accounts1.get(0));
    }

    @Test
    void getByPhoneNumberTest() {
        Account account = service.getById(1L);
        assertNotNull(account);
        assertEquals(testAccount1, account);
        assertEquals("TestName1", account.getName());
        assertEquals("+799999999",account.getPhoneNumber());
        assertEquals("test1@test.test",account.getEmail());
        assertEquals("TestSurname1",account.getSurname());
        assertNull(account.getProfilePicture());
    }


    @Test
    void getByIdTest(){
        Account account = service.getById(2L);
        assertNotNull(account);
        assertEquals(testAccount2, account);
        assertEquals("TestName2", account.getName());
    }

    @Test
    void errorFindByIdTest() {
       EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> service.getById(3L));
       assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void errorFindByPhoneTest() {
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> service.getByPhoneNumber("+77777777"));
        assertEquals("Account with phone number +77777777 not found", exception.getMessage());
    }

}
