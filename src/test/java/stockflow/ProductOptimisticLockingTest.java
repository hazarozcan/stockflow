package stockflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

import stockflow.Product.Product;
import stockflow.Product.ProductRepository;

@SpringBootTest
@ActiveProfiles("test")
public class ProductOptimisticLockingTest {

    @Autowired
    ProductRepository productRepository;

    @Test
    public void optimisticLockingTest() {
        
        Product product = new Product("Asus TUF-K3", "348957394",  new BigDecimal("150.00"), new BigDecimal("200.00"), 10);
        productRepository.save(product);
        Long productId = product.getId();

        try{

        Optional<Product> firstProduct = productRepository.findByBarcodenumber(product.getBarcodenumber());
        Optional<Product> secondProduct = productRepository.findByBarcodenumber(product.getBarcodenumber());

        Product prd1 = firstProduct.orElseThrow();
        Product prd2 = secondProduct.orElseThrow();
        prd1.decreaseStock(7);
        productRepository.saveAndFlush(prd1);
        prd2.decreaseStock(6);

        assertThrows(
                OptimisticLockingFailureException.class,
                () -> productRepository.saveAndFlush(prd2));

        Optional<Product> resultProduct = productRepository.findByBarcodenumber(product.getBarcodenumber());
        product = resultProduct.orElseThrow();
        assertEquals(3,product.getStocklevel());
        }
        finally {
            productRepository.deleteById(productId);
        }
        
        

        

        
    }

}
