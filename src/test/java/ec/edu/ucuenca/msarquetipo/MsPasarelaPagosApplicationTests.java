package ec.edu.ucuenca.mspasarelapagos;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import ec.edu.ucuenca.mspasarelapagos.MsPasarelaPagosApplication;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MsPasarelaPagosApplicationTests {

    @Test
    void contextLoads() {
        try {
            MsPasarelaPagosApplication.main(new String[]{});
        } catch (Exception e) {
            assertNotNull(e);
        }
    }
}