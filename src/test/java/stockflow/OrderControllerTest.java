package stockflow;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import jakarta.transaction.Transactional;
import stockflow.product.Product;
import stockflow.product.ProductRepository;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class OrderControllerTest {
    
    @Autowired
    ProductRepository productRepository;
    
    @Autowired
    MockMvc mockMvc;

    @Test
    @Transactional
    void createOrderAndAddItemTest() throws Exception {
       
        Product product = new Product(
                "Apple Airpods Pro",
                "123456789",
                new BigDecimal("100"),
                new BigDecimal("150"),
                20);

        productRepository.save(product);
        ResultActions result = mockMvc.perform(post("/orders"));
        result.andExpect(status().isCreated());
        String location = result.andReturn().getResponse().getHeader("Location");

        String json = """
        {
            "barcode" : "123456789",
            "quantity" : 2
        }
        """;

        ResultActions result2 = mockMvc.perform(post(location + "/items").contentType(MediaType.APPLICATION_JSON).content(json));
        result2.andExpect(status().isNoContent());

        ResultActions result3 = mockMvc.perform(get(location));
        result3.andExpect(status().isOk());
        result3.andExpect(jsonPath("$.orderItems[0].quantity").value(2));
        result3.andExpect(jsonPath("$.orderItems[0].barcode").value("123456789"));
        result3.andExpect(jsonPath("$.orderItems[0].unitPrice").value(150));


    }

}
