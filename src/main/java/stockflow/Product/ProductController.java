package stockflow.Product;

import org.springframework.web.bind.annotation.RequestBody;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import stockflow.Product.Dto.ProductCreateRequest;
import stockflow.Product.Dto.ProductResponse;
import stockflow.Product.Dto.ProductStatusUpdateRequest;
import stockflow.Product.Dto.ProductUpdateRequest;
import stockflow.Product.Dto.StockUpdateRequest;


@RestController
public class ProductController {
   
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;

    }

    /* İstemciden sunucuya gelen işlemleri karşılar.
    Karşılanan ürünü sisteme kaydeder.
    İstemciye ürünün hangi aderesten sorgulanabileceğini bildirir.*/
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

    /* Sistemde kayıtlı olan tüm ürünleri 
    istemciye uygun formata dönüştürerek gönderir. */
    @GetMapping("/products")
    public Collection<ProductResponse> getAllProducts() {

        ArrayList<ProductResponse> productResponses = new ArrayList<>();

        for (Product product : productService.getAllProducts()) {
            productResponses.add(toResponse(product));
        }
        return productResponses;
    }

    /*İstemciye gönderilecek Product nesnesini
    istemciye gönderilmeye uygun bir ProductResponse nesnesine dönüştürmek*/
    private ProductResponse toResponse(Product product) {

        ProductResponse productResponse = new ProductResponse(product.getProductname(), product.getBarcodenumber(),product.getStocklevel(),product.getProductstatus());
        return productResponse;

    }

    @GetMapping("/products/{barcode}")
    public ResponseEntity<ProductResponse> getProductByBarcode(@PathVariable String barcode) {

        Product product = productService.getProductByBarcode(barcode);

        return ResponseEntity.ok(toResponse(product));
    }

    @PatchMapping("/products/{barcode}/stock/increase")
    public ResponseEntity<Void> increaseStock(
        @PathVariable String barcode,
        @RequestBody @Valid StockUpdateRequest request){

            productService.increaseStock(barcode, request.amount());
            return ResponseEntity.noContent().build();
    } 

    @PatchMapping ("/products/{barcode}/stock/decrease")
    public ResponseEntity<Void> decreaseStock(
        @PathVariable String barcode,
        @RequestBody @Valid StockUpdateRequest request){
            
            productService.decreaseStock(barcode, request.amount());
            return ResponseEntity.noContent().build(); 

    }
    
    /* Ürün kalemi güncelleme işlemini tamamlar. */
    @PutMapping("/products/{barcode}/details")
    public ResponseEntity<Void> updateProduct(
        @PathVariable String barcode,
        @RequestBody @Valid ProductUpdateRequest productUpdateRequest){
           
            productService.updateProductDetails(barcode, productUpdateRequest.productName(),productUpdateRequest.costprice(), productUpdateRequest.saleprice());
            return ResponseEntity.noContent().build();
    }

    @PatchMapping("/products/{barcode}/status")
    public ResponseEntity<Void> updateStatus(
        @PathVariable String barcode,
        @RequestBody @Valid ProductStatusUpdateRequest productStatusUpdateRequest){
        
            productService.updateProductStatus(barcode,productStatusUpdateRequest.status());
            return ResponseEntity.noContent().build();


    }

    

    

    
}
