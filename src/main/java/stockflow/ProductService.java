package stockflow;

import java.util.Collection;

import org.springframework.stereotype.Service;

@Service 
public class ProductService {
    
    private final Inventory inventory;

    public ProductService(Inventory inventory) {
        this.inventory = inventory;
    }
    public void addProduct(Product product){
        inventory.addProduct(product);
    }
    public Collection<Product> getAllProducts(){
        return inventory.getAllProducts();
    }
    public Product getProductByBarcode(String barcode){
        
        Product product = inventory.getProductByBarcode(barcode);
        if (product == null) {       
            throw new ProductNotFoundException(barcode);           
        }       
        return product;
    }

    
    
}
