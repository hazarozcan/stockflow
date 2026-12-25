package stockflow;

import java.util.Collection;
import java.util.Optional;

import org.springframework.stereotype.Service;

import stockflow.exception.*;

@Service 
public class ProductService {
    
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
        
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
    /* Spring Data JPA ' nın hazır olarak sunduğu "findAll()" 
    metodu ile VT'dan dönen listeyi doğrudan geri döndürüyoruz. */
    public Collection<Product> getAllProducts(){
        
        return productRepository.findAll();
    }

    /* Veri Tabanından Barkod ile ürün bulma işlemi gerçekleştirir.
    Ürün mevcut değilse hata fırlatır. */
    public Product getProductByBarcode(String barcode){
           
        Product product = productRepository.findByBarcodenumber(barcode)
        .orElseThrow(() -> new ProductNotFoundException(barcode));
       
        return product;
    }

    /* Barkodu verilen elemanın stok arttırma işlemini yapıyoruz */
    public void increaseStock(String barcode,int amount){
      
        Product product = getProductByBarcode(barcode);
        product.increaseStock(amount);
        productRepository.save(product);

    }

    public void decreaseStock(String barcode, int amount){
        
        Product product = getProductByBarcode(barcode);
        product.decreaseStock(amount);
        productRepository.save(product);
    }

    /* Data base'den ürün stok sorgusu */
    public boolean hasEnoughStock(String barcode,int quantity){
        
        if (quantity <= 0 ) {
            throw new IllegalArgumentException("Quantity must be greater than 0");    
        }
        Product product = getProductByBarcode(barcode);
        
        if (product.getStocklevel() >= quantity) {
            return true;
        }
        return false;
    }

    /* Ürünü inaktif hale getirir. */
    public void discontinueProduct(String barcode){

        Product product = getProductByBarcode(barcode);
        product.setProductstatus(ProductStatus.DISCONTINUED);
        productRepository.save(product);

    }

    public void updateProductDetails(String barcode,String productName,double costprice, double saleprice){

        Product product = getProductByBarcode(barcode);

        product.setProductname(productName);
        product.setCostprice(costprice);
        product.setSaleprice(saleprice);

        productRepository.save(product);  
    }

    public void updateProductStatus(String barcode, ProductStatus status){
        Product product = getProductByBarcode(barcode);
        product.setProductstatus(status);
        productRepository.save(product);


    }
     

}
