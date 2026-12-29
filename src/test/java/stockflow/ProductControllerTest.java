package stockflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;



import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import stockflow.product.Product;
import stockflow.product.ProductRepository;
import stockflow.product.ProductStatus;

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

        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"),10);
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

        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), 10);
        productRepository.save(product);
        ResultActions result = mockMvc.perform(get("/products/{barcode}", product.getBarcodenumber()));

        result.andExpect(status().isOk());
        result.andExpect(jsonPath("$.productName").value(product.getProductname()));
        result.andExpect(jsonPath("$.barcode").value(product.getBarcodenumber()));
        result.andExpect(jsonPath("$.stockLevel").value(product.getStocklevel()));
    }

    @Test
    void getProductByBarcodeNotFoundTest() throws Exception {

        ResultActions result = mockMvc.perform(get("/products/{barcode}", "9999999"));
        result.andExpect(status().isNotFound());

    }

    @Test
    @Transactional
    void createProductTest() throws Exception {

        String json = """
                {
                    "productName" : "Logitech Keyboard",
                    "barcodenumber" : "12345678",
                    "costprice" : 200,
                    "saleprice" : 350,
                    "stocklevel" : 15
                }
                """;
        ResultActions result = mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(json));

        result.andDo(print());
        result.andExpect(status().isCreated());
        result.andExpect(header().string("Location", "/products/12345678"));
        Optional<Product> opt = productRepository.findByBarcodenumber("12345678");
        assertTrue(opt.isPresent());

    }

    @Test
    @Transactional
    void createProductWithInvalidNameTest() throws Exception {
        String json = """
                {

                    "productName" : " ",
                    "barcodenumber" : "12345678",
                    "costprice" : 200,
                    "saleprice" : 350,
                    "stocklevel" : 15
                }
                """;
        ResultActions result = mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(json));
        Optional<Product> opt = productRepository.findByBarcodenumber("12345678");
        assertFalse(opt.isPresent());
        result.andExpect(status().isBadRequest());
        result.andExpect(jsonPath("$.productName").isString());
    }

    @Test
    @Transactional
    void createDuplicateProductTest() throws Exception {
        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), 10);
        productRepository.save(product);
        String json = """
                {
                    "productName" : "Asus TUF-K3",
                    "barcodenumber" : "89579456",
                    "costprice" : 200,
                    "saleprice" : 350,
                    "stocklevel" : 15
                }
                """;
        ResultActions result = mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(json));
        result.andExpect(status().isConflict());
        Optional<Product> opt = productRepository.findByBarcodenumber(product.getBarcodenumber());
        Product savedProduct = opt.orElseThrow();
        assertEquals("Logitech Mouse", savedProduct.getProductname());
        assertEquals(10, savedProduct.getStocklevel());
    }

    @Test
    @Transactional
    void increaseStockTest() throws Exception {
        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), 10);
        productRepository.save(product);
        String json = """
                {
                    "amount" : 5
                }
                """;
        ResultActions result = mockMvc.perform(patch("/products/{barcode}/stock/increase", product.getBarcodenumber())
                .contentType(MediaType.APPLICATION_JSON).content(json));

        result.andExpect(status().isNoContent());
        Optional<Product> opt = productRepository.findByBarcodenumber(product.getBarcodenumber());
        product = opt.orElseThrow();
        assertEquals(15, product.getStocklevel());

    }

    @Test
    @Transactional
    void decreaseStockTest() throws Exception {
        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), 10);
        productRepository.save(product);
        String json = """
                {
                    "amount" : 10
                }
                """;
        ResultActions result = mockMvc.perform(patch("/products/{barcode}/stock/decrease", product.getBarcodenumber())
                .contentType(MediaType.APPLICATION_JSON).content(json));

        result.andExpect(status().isNoContent());
        Optional<Product> opt = productRepository.findByBarcodenumber(product.getBarcodenumber());
        product = opt.orElseThrow();
        assertEquals(0, product.getStocklevel());

    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -5 })
    @Transactional
    void increaseStockWithInvalidAmountTest(int amount) throws Exception {

        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), 10);
        productRepository.save(product);
        String json = """
                {
                    "amount": %d
                }
                """.formatted(amount);
        ResultActions result = mockMvc.perform(patch("/products/{barcode}/stock/increase", product.getBarcodenumber())
                .contentType(MediaType.APPLICATION_JSON).content(json));

        result.andExpect(status().isBadRequest());
        result.andExpect(jsonPath("$.amount").isString());
        Optional<Product> opt = productRepository.findByBarcodenumber(product.getBarcodenumber());
        product = opt.orElseThrow();
        assertEquals(10, product.getStocklevel());

    }

    @Test
    @Transactional
    void updateProductDetailsTest() throws Exception {
        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), 10);
        productRepository.save(product);

        String json = """
                {
                  "productName" : "Logitech MouseV2",
                  "costprice" : 90,
                  "saleprice" : 120
                }
                """;
        ResultActions result = mockMvc.perform(put("/products/{barcode}/details", product.getBarcodenumber())
                .content(json).contentType(MediaType.APPLICATION_JSON));
        result.andExpect(status().isNoContent());
        Optional<Product> opt = productRepository.findByBarcodenumber(product.getBarcodenumber());
        product = opt.orElseThrow();

        assertEquals("89579456", product.getBarcodenumber());
        assertEquals("Logitech MouseV2", product.getProductname());
        assertEquals(0,product.getCostprice().compareTo(new BigDecimal("90")));
        assertEquals(0, product.getSaleprice().compareTo(new BigDecimal("120")));
        assertEquals(10, product.getStocklevel());
        assertEquals(ProductStatus.ACTIVE, product.getProductstatus());

    }

    @Test
    @Transactional
    void updateProductWithInvalidPriceTest() throws Exception {
        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), 10);
        productRepository.save(product);

        String json = """
                {
                  "productName" : "Logitech MouseV2",
                  "costprice" : 90,
                  "saleprice" : -120
                }
                """;
        ResultActions result = mockMvc.perform(put("/products/{barcode}/details", product.getBarcodenumber())
                .content(json).contentType(MediaType.APPLICATION_JSON));
        result.andExpect(status().isBadRequest());
        Optional<Product> opt = productRepository.findByBarcodenumber(product.getBarcodenumber());
        product = opt.orElseThrow();
        result.andExpect(jsonPath("$.saleprice").isString());
        assertEquals("Logitech Mouse", product.getProductname());
        assertEquals(0, product.getCostprice().compareTo(new BigDecimal("100")));
        assertEquals(0 , product.getSaleprice().compareTo(new BigDecimal("150")));
    }

    @Test
    @Transactional
    void updateProductNotFoundTest() throws Exception {

        String json = """
                {
                  "productName" : "Logitech MouseV2",
                  "costprice" : 90,
                  "saleprice" : 120
                }
                """;
        ResultActions result = mockMvc.perform(
                put("/products/{barcode}/details", "99999999").content(json).contentType(MediaType.APPLICATION_JSON));
        result.andExpect(status().isNotFound());

    }

    @Test
    @Transactional
    void updateProductStatusTest() throws Exception {
        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), 10);
        productRepository.save(product);

        String json = """
                {
                  "status" : "INACTIVE"
                }
                """;
        ResultActions result = mockMvc.perform(patch("/products/{barcode}/status", product.getBarcodenumber())
                .content(json).contentType(MediaType.APPLICATION_JSON));
        result.andExpect(status().isNoContent());
        Optional<Product> opt = productRepository.findByBarcodenumber(product.getBarcodenumber());
        product = opt.orElseThrow();
        assertEquals(ProductStatus.INACTIVE, product.getProductstatus());
        assertEquals(10, product.getStocklevel());

    }

    @Test
    @Transactional
    void updateDiscontinuedProductStatusTest() throws Exception {

        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), 10);
        product.setProductstatus(ProductStatus.DISCONTINUED);
        productRepository.save(product);

        String json = """
                {
                  "status" : "ACTIVE"
                }
                """;
        ResultActions result = mockMvc.perform(patch("/products/{barcode}/status", product.getBarcodenumber())
                .content(json).contentType(MediaType.APPLICATION_JSON));
        result.andExpect(status().isConflict());
        Optional<Product> opt = productRepository.findByBarcodenumber(product.getBarcodenumber());
        product = opt.orElseThrow();
        assertEquals(ProductStatus.DISCONTINUED, product.getProductstatus());

    }

    @Test
    @Transactional
    void boundaryValueTest() throws Exception {
        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), (Integer.MAX_VALUE - 1));
        productRepository.save(product);

        String json = """
                {
                  "amount" : 1
                }
                """;
        
                ResultActions result = mockMvc.perform(patch("/products/{barcode}/stock/increase", product.getBarcodenumber())
                .content(json).contentType(MediaType.APPLICATION_JSON));
        result.andExpect(status().isNoContent());
        Optional<Product>  endedProduct = productRepository.findByBarcodenumber(product.getBarcodenumber());    

        product= endedProduct.orElseThrow();
        assertEquals(Integer.MAX_VALUE, product.getStocklevel());
    }

    @Test
    @Transactional
    void stockLimitExceededTest() throws Exception {
        Product product = new Product("Logitech Mouse", "89579456",  new BigDecimal("100.00"), new BigDecimal("150.00"), Integer.MAX_VALUE);
        productRepository.save(product);

        String json = """
                {
                  "amount" : 1
                }
                """;
        
                ResultActions result = mockMvc.perform(patch("/products/{barcode}/stock/increase", product.getBarcodenumber())
                .content(json).contentType(MediaType.APPLICATION_JSON));
        result.andExpect(status().isConflict());
        Optional<Product>  endedProduct = productRepository.findByBarcodenumber(product.getBarcodenumber());    

        product= endedProduct.orElseThrow();
        assertEquals(Integer.MAX_VALUE, product.getStocklevel());
    }

}