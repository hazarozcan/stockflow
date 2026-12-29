package stockflow.Product;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import stockflow.Product.exception.InsufficientStockException;
import stockflow.Product.exception.InvalidProductStatusTransitionException;
import stockflow.Product.exception.StockLimitExceededException;

@Entity
@Table(name = "products")
public class Product {

    @Version
    private Long version;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_name")
    private String productname;

    @Column(name = "barcode")
    private String barcodenumber;

    @Column(name = "cost_price")
    private BigDecimal costprice;

    @Column(name = "sale_price")
    private BigDecimal saleprice;

    @Column(name = "stock_level")
    private int stocklevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_status")
    private ProductStatus productstatus;

    protected Product() {

    }

    public Product(String productname, String barcodenumber, BigDecimal costprice, BigDecimal saleprice,
            int stocklevel) {

        setProductname(productname);
        setBarcodenumber(barcodenumber);
        setCostprice(costprice);
        setSaleprice(saleprice);
        setStocklevel(stocklevel);
        this.productstatus = ProductStatus.ACTIVE;

    }

    public void increaseStock(int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException("Enter a valid value");
        }

        if (amount > (Integer.MAX_VALUE - this.stocklevel)) {
            throw new StockLimitExceededException(this.stocklevel, amount);
        }

        this.stocklevel = this.stocklevel + amount;

    }

    public void decreaseStock(int amount) {

        if (amount > 0 && this.stocklevel >= amount) {
            this.stocklevel = this.stocklevel - amount;
        } else if (amount <= 0) {
            throw new IllegalArgumentException("Please Enter a valid value");
        } else {
            throw new InsufficientStockException(this.stocklevel, amount);
        }
    }

    public void setBarcodenumber(String barcodenumber) {

        if (barcodenumber == null || barcodenumber.isEmpty()) {
            throw new IllegalArgumentException("Please enter a valid value");
        }
        for (int i = 0; i < barcodenumber.length(); i++) {

            if (!('0' <= barcodenumber.charAt(i) && barcodenumber.charAt(i) <= '9')) {

                throw new IllegalArgumentException("Please enter only positive integers");
            }
        }
        this.barcodenumber = barcodenumber;
    }

    public void setCostprice(BigDecimal costprice) {
       validatePrice(costprice);
       this.costprice = costprice;
    }

    public void setSaleprice(BigDecimal saleprice) {

        validatePrice(saleprice);
        this.saleprice = saleprice;
    }

    private void setStocklevel(int stocklevel) {
        if (stocklevel >= 0) {
            this.stocklevel = stocklevel;
        } else {
            throw new IllegalArgumentException("Enter a valid value");
        }

    }

    public void setProductstatus(ProductStatus productstatus) {
        if (productstatus == null) {
            throw new IllegalArgumentException("Please enter a valid value");
        } else if (this.productstatus == ProductStatus.DISCONTINUED) {
            throw new InvalidProductStatusTransitionException(productstatus);
        } else {
            this.productstatus = productstatus;
        }

    }

    public void setProductname(String productname) {
        if (productname == null || productname.isBlank()) {
            throw new IllegalArgumentException("Please enter a valid value");

        } else {
            this.productname = productname;
        }
    }

    public String getBarcodenumber() {
        return barcodenumber;
    }

    public BigDecimal getCostprice() {
        return costprice;
    }

    public BigDecimal getSaleprice() {
        return saleprice;
    }

    public int getStocklevel() {
        return stocklevel;
    }

    public ProductStatus getProductstatus() {
        return productstatus;
    }

    public String getProductname() {
        return productname;
    }

    public Long getId() {
        return id;
    }

    private void validatePrice(BigDecimal price) {

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }

        if (price.scale() > 2) {
            throw new IllegalArgumentException("Price cannot exceed two decimal places");
        }

        if ((long) price.precision() - price.scale() > 10) {
            throw new IllegalArgumentException("Price exceeds the maximum limit");
        }
    }

}
