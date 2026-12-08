package stockflow;

import org.springframework.stereotype.Repository;

import stockflow.Exception.DuplicateProductException;

import java.util.Collection;
import java.util.HashMap;
import java.util.ArrayList;

@Repository 
public class Inventory {

    private HashMap<String, Product> productCatalog = new HashMap<>();

    public void addProduct(Product product) {

        if (product == null) {
            throw new IllegalArgumentException("Enter a valid value!");
        } else if (productCatalog.containsKey(product.getBarcodenumber())) {
            throw new DuplicateProductException(product.getBarcodenumber());
        } 
        
        productCatalog.put(product.getBarcodenumber(), product);
        
    }

    public Product getProductByBarcode(String barcode) {
        return productCatalog.get(barcode);
    }

    public Collection<Product> getAllProducts() {
        return new ArrayList<>(productCatalog.values());
    }

    public void discontinueProduct(String barcode) {

        Product product = getProductByBarcode(barcode);

        if (product == null) {
            throw new IllegalArgumentException("Enter e valid value");
        } else {
            product.setProductstatus(ProductStatus.DISCONTINUED);
        }

    }

    public boolean hasEnoughStock(String barcode, int quantity) {

        if (barcode == null || barcode.isEmpty() || quantity <= 0) {
            throw new IllegalArgumentException("Enter a valid value");
        }

        if (getProductByBarcode(barcode) == null) {
            throw new IllegalArgumentException("Product not found");
        }

        Product product = getProductByBarcode(barcode);

        if (product.getStocklevel() < quantity) {
            return false;
        }
        return true;
    }

    public void decreaseStock(String barcode, int quantity) {

        Product product = getProductByBarcode(barcode);
        if (product == null) {
            throw new IllegalArgumentException("Enter a valid value");
        }
        product.decreaseStock(quantity);
    }

    public void increaseStock(String barcode, int quantity) {
        Product product = getProductByBarcode(barcode);
        if (product == null) {
            throw new IllegalArgumentException("Enter a valid value!");
        }
        product.increaseStock(quantity);
    }
}
