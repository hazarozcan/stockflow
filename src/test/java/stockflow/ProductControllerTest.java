package stockflow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Test
    @Transactional
    void getAllProductsTest() throws Exception {

        Product product = new Product("Logitech Mouse", "89579456", 100, 150, 10);
        productRepository.save(product);
        ResultActions result = mockMvc.perform(get("/products"));
        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$").isArray());
        result.andExpect(jsonPath("$[0].productName").value("Logitech Mouse"));
        result.andExpect(jsonPath("$[0].barcode").value("89579456"));
        result.andExpect(jsonPath("$[0].stockLevel").value(10));
    }

    @Test
    @Transactional
    void getProductByBarcodeTest() throws Exception {

        Product product = new Product("Logitech Mouse", "89579456", 100, 150, 10);
        productRepository.save(product);
        ResultActions result = mockMvc.perform(get("/products/{barcode}", product.getBarcodenumber()));

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.productName").value(product.getProductname()));
        result.andExpect(jsonPath("$.barcode").value(product.getBarcodenumber()));
        result.andExpect(jsonPath("$.stockLevel").value(product.getStocklevel()));
    }

    @Test    
    void getProductByBarcodeNotFoundTest() throws Exception{
       
        ResultActions result = mockMvc.perform(get("/products/{barcode}","9999999"));
        result.andExpect(status().isNotFound());

    }


}


