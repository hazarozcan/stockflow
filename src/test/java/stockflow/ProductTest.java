package stockflow;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import stockflow.Product.Product;

import org.junit.jupiter.params.provider.NullSource;

public class ProductTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0","-1","10.001","10000000000.00"})
    void invalidPriceTest(String price){

        BigDecimal invalidPrice = price == null ? null : new BigDecimal(price);
        Product product = new Product("Apple Airpods Pro", "123456789", new BigDecimal("100"), new BigDecimal("150"), 20 );
        assertThrows(IllegalArgumentException.class, () -> product.setCostprice(invalidPrice));
        assertThrows(IllegalArgumentException.class, () -> product.setSaleprice(invalidPrice));
    
    
    }

}
