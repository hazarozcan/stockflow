package stockflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import stockflow.Product.Product;
import stockflow.Product.ProductRepository;
import stockflow.Product.exception.GlobalExceptionHandler;

@SpringBootTest
@ActiveProfiles("test")
public class ProductRepositoryTest {

    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;


    @Autowired
    ProductRepository productRepository; 

    @Test
    void repositoryTest() {

        Product product = new Product("Asus TUF-K3", "348957394", new BigDecimal("150.00"), new BigDecimal("200.00"),
                10);
        productRepository.save(product);
        Long id = product.getId();
        try {

            Product product2 = new Product("Hyper-X Cloud 2", "348957394", new BigDecimal("300.00"),
                    new BigDecimal("400.00"), 30);

            DataIntegrityViolationException exc = assertThrows(DataIntegrityViolationException.class,
                    () -> productRepository.saveAndFlush(product2));
            ResponseEntity<String> entity = globalExceptionHandler.handleDataIntegrityViolationException(exc);
            assertEquals(HttpStatus.CONFLICT,entity.getStatusCode());

        } finally {
            productRepository.deleteById(id);
        }

    }

}
