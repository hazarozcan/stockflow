package stockflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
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

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import stockflow.order.Order;

import stockflow.order.OrderRepository;
import stockflow.product.Product;
import stockflow.product.ProductRepository;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class OrderControllerTest {

        @Autowired
        ProductRepository productRepository;

        @Autowired
        OrderRepository orderRepository;

        @PersistenceContext
        private EntityManager entityManager;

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

                ResultActions result2 = mockMvc
                                .perform(post(location + "/items").contentType(MediaType.APPLICATION_JSON)
                                                .content(json));
                result2.andExpect(status().isNoContent());

                ResultActions result3 = mockMvc.perform(get(location));
                result3.andExpect(status().isOk());
                result3.andExpect(jsonPath("$.orderItems[0].quantity").value(2));
                result3.andExpect(jsonPath("$.orderItems[0].barcode").value("123456789"));
                result3.andExpect(jsonPath("$.orderItems[0].unitPrice").value(150));

        }

        @Test
        @Transactional
        void updateItemQuantityTest() throws Exception {

                Product product = new Product(
                                "Apple Airpods Pro",
                                "123456789",
                                new BigDecimal("100"),
                                new BigDecimal("150"),
                                20);

                productRepository.save(product);
                Order order = new Order();
                order.addItem(product, 2);
                orderRepository.saveAndFlush(order);
                Long itemId = order.getOrderItems().get(0).getId();
                String json = """
                                {
                                    "quantity" : 5
                                }
                                """;

                ResultActions result = mockMvc
                                .perform(patch("/orders/{orderId}/items/{itemId}/quantity", order.getId(), itemId)
                                                .contentType(MediaType.APPLICATION_JSON).content(json));
                orderRepository.flush();
                entityManager.clear();
                result.andExpect(status().isNoContent());

                ResultActions getResult = mockMvc.perform(get("/orders/{orderId}", order.getId()));
                getResult.andExpect(status().isOk());

                getResult.andExpect(jsonPath("$.orderItems.length()").value(1));
                getResult.andExpect(jsonPath("$.orderItems[0].quantity").value(5));
                getResult.andExpect(jsonPath("$.orderItems[0].id").value(itemId));
                getResult.andExpect(jsonPath("$.orderItems[0].unitPrice").value(150));

                Product savedProduct = productRepository.findById(product.getId()).orElseThrow();
                assertEquals(20, savedProduct.getStocklevel());

        }

        @Test
        @Transactional
        void updateItemQuantityNotFoundTest() throws Exception {

                Order order = new Order();
                orderRepository.save(order);

                String json = """
                                {
                                        "quantity" : 5
                                }
                                """;

                ResultActions result = mockMvc
                                .perform(patch("/orders/{orderId}/items/{itemId}/quantity", order.getId(), 87)
                                                .contentType(MediaType.APPLICATION_JSON).content(json));

                result.andExpect(status().isNotFound());

        }

        @Test
        @Transactional
        void removeItemTest() throws Exception {
                Product product = new Product("Apple Airpods Pro", "123456789", new BigDecimal("100"),
                                new BigDecimal("150"), 20);
                Product product2 = new Product("Logitech Mouse", "89579456", new BigDecimal("100.00"),
                                new BigDecimal("150.00"), 10);

                productRepository.save(product);
                productRepository.save(product2);
                Order order = new Order();
                order.addItem(product, 1);
                order.addItem(product2, 1);
                orderRepository.saveAndFlush(order);
                Long itemId = order.getOrderItems().get(0).getId();

                ResultActions result = mockMvc
                                .perform(delete("/orders/{orderId}/items/{itemId}", order.getId(), itemId));
                result.andExpect(status().isNoContent());

                orderRepository.flush();
                entityManager.clear();

                ResultActions getResult = mockMvc
                                .perform(get("/orders/{orderId}", order.getId()));

                getResult.andExpect(status().isOk());

                getResult.andExpect(jsonPath("$.orderItems[0].barcode").value("89579456"));

        }

}
