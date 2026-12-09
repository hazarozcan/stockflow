package stockflow;

import java.util.Collection;
import java.util.Optional;

import org.springframework.stereotype.Service;

import stockflow.exception.*;

@Service 
public class ProductService {
    
    private final ProductRepository productRepository;
    private final Inventory inventory;

    public ProductService(Inventory inventory,ProductRepository productRepository) {
        this.productRepository = productRepository;
        this.inventory = inventory;
    }
    
    /* Ürünümüzü methoda gönderilen barkod ile mevcudiyet sorgusu yapıyoruz.
    Eğer ürün VT'de mevcut değilse VT'a ekleme işlemi yapıyoruz. */
    public void addProduct(Product product){
        
        Optional<Product> optionalProduct = productRepository.findByBarcodenumber(product.getBarcodenumber());
        if (optionalProduct.isPresent()) {
            throw new DuplicateProductException(product.getBarcodenumber());

        }
        productRepository.save(product);
        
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
