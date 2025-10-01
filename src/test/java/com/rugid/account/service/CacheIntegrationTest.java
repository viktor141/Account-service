package com.rugid.account.service;

import com.rugid.account.core.entity.Account;
import com.rugid.account.core.repository.AccountRepository;
import com.rugid.account.repository.UserRepository;
import com.rugid.account.domain.User;
import com.rugid.account.core.adapter.AccountPersistenceAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.test.mock.mockito.SpyBean;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class CacheIntegrationTest {

    @SpyBean
    private UserRepository userRepository;

    @SpyBean
    private AccountRepository accountRepository;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private AccountPersistenceAdapter accountPersistenceAdapter;

    @Autowired
    private CacheManager cacheManager;

    @Test
    public void testUserCaching() {
        // Создаем тестового пользователя
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEnabled(true);
        user = userRepository.save(user);

        // Очищаем кэш
        cacheManager.getCache("users").clear();

        // Первый вызов - загрузка из БД и помещение в кэш
        var result1 = userDetailsService.loadUserById(user.getId());
        assertThat(result1).isNotNull();

        // Повторный вызов - должен прийти из кэша
        var result2 = userDetailsService.loadUserById(user.getId());
        assertThat(result2).isNotNull();

        // Репозиторий должен быть вызван только один раз
        verify(userRepository, times(1)).findById(user.getId());

        // Проверяем, что кэш существует
        assertThat(cacheManager.getCache("users")).isNotNull();
    }

    @Test
    public void testAccountCacheEvictionOnSave() {
        // Создаем и сохраняем аккаунт
        Account account = new Account();
        account.setId(2L);
        account.setPhoneNumber("+1987654321");
        account = accountRepository.save(account);

        // Очищаем кэш
        cacheManager.getCache("accounts").clear();

        // Прогреваем кэш: первый вызов из БД, второй из кэша
        Account cached1 = accountPersistenceAdapter.getById(account.getId());
        assertThat(cached1).isNotNull();
        Account cached2 = accountPersistenceAdapter.getById(account.getId());
        assertThat(cached2).isNotNull();
        verify(accountRepository, times(1)).findById(account.getId());

        // Сохраняем аккаунт (аннотировано @CacheEvict по ключу id) — кэш должен быть выселен
        account.setPhoneNumber("+1987654322");
        accountPersistenceAdapter.save(account);

        // Следующий вызов снова должен пойти в БД из‑за выселения
        Account afterEvict = accountPersistenceAdapter.getById(account.getId());
        assertThat(afterEvict).isNotNull();
        verify(accountRepository, times(2)).findById(account.getId());

        // И сразу повторный вызов — уже из нового кэша, без дополнительного запроса к БД
        Account afterRecache = accountPersistenceAdapter.getById(account.getId());
        assertThat(afterRecache).isNotNull();
        verify(accountRepository, times(2)).findById(account.getId());
    }

    @Test
    public void testAccountCaching() {
        // Создаем тестовый аккаунт
        Account account = new Account();
        account.setId(1L);
        account.setPhoneNumber("+1234567890");
        account = accountRepository.save(account);

        // Очищаем кэш
        cacheManager.getCache("accounts").clear();

        // Первый вызов - загрузка из БД и помещение в кэш
        Account result1 = accountPersistenceAdapter.getById(account.getId());
        assertThat(result1).isNotNull();

        // Повторный вызов - должен прийти из кэша
        Account result2 = accountPersistenceAdapter.getById(account.getId());
        assertThat(result2).isNotNull();

        // Репозиторий должен быть вызван только один раз
        verify(accountRepository, times(1)).findById(account.getId());

        // Проверяем, что кэш существует
        assertThat(cacheManager.getCache("accounts")).isNotNull();
    }

    @Test
    public void testCacheEviction() {
        // Создаем тестового пользователя
        User user = new User();
        user.setUsername("testuser2");
        user.setEmail("test2@example.com");
        user.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi");
        user.setFirstName("Test2");
        user.setLastName("User2");
        user.setEnabled(true);
        user = userRepository.save(user);

        // Очищаем кэш
        cacheManager.getCache("users").clear();

        // Загружаем пользователя (должен попасть в кэш)
        var result = userDetailsService.loadUserById(user.getId());
        assertThat(result).isNotNull();

        // Проверяем, что кэш существует (Redis работает)
        assertThat(cacheManager.getCache("users")).isNotNull();
    }

}
