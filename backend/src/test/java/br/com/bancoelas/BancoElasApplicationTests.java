package br.com.bancoelas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Garante que a aplicação inteira sobe (configuração, beans, banco). */
@SpringBootTest
@ActiveProfiles("test")
class BancoElasApplicationTests {

    @Test
    void contextoSobe() {
    }
}
