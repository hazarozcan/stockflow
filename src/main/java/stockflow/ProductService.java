package stockflow;

import java.util.Collection;

import org.springframework.stereotype.Service;

import stockflow.Exception.ProductNotFoundException;

@Service 
public class ProductService {
    
    private final ProductRepository productRepository;
    private final Inventory inventory;

    public ProductService(Inventory inventory,ProductRepository productRepository) {
        this.productRepository = productRepository;
        this.inventory = inventory;
    }
    
    public void addProduct(Product product){
        inventory.addProduct(product);
    }

    public Collection<Product> getAllProducts(){
        return inventory.getAllProducts();
    }

    public Product getProductByBarcode(String barcode){
           

        Product product = productRepository.findByBarcodenumber(barcode)
        .orElseThrow(() -> new ProductNotFoundException(barcode));
       
        return product;
    }

    
    
}
