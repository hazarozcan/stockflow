package stockflow;

import org.springframework.web.bind.annotation.RequestBody;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;


@RestController
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;

    }

    @PostMapping("/products")
    public ResponseEntity<Void> createProduct(@Valid @RequestBody ProductCreateRequest productcreatrequest) {

        Product product = new Product(
            productcreatrequest.productName(),
            productcreatrequest.barcodenumber(),
            productcreatrequest.costprice(),
            productcreatrequest.saleprice(),
            productcreatrequest.stocklevel()
        );
        productService.addProduct(product);
        URI location = URI.create("/products/" + product.getBarcodenumber());
        return ResponseEntity.created(location).build();              
    }

    @GetMapping("/products")
    public Collection<ProductResponse> getAllProducts() {

        ArrayList<ProductResponse> productResponses = new ArrayList<>();

        for (Product product : productService.getAllProducts()) {
            productResponses.add(toResponse(product));
        }
        return productResponses;
    }

    private ProductResponse toResponse(Product product) {

        ProductResponse productResponse = new ProductResponse(product.getProductname(), product.getBarcodenumber(),
                product.getStocklevel());
        return productResponse;

    }

    @GetMapping("/products/{barcode}")
    public ResponseEntity<ProductResponse> getProductByBarcode(@PathVariable String barcode) {

        Product product = productService.getProductByBarcode(barcode);

        return ResponseEntity.ok(toResponse(product));
    }

}
