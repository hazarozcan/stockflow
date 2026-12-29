package stockflow.Product.Dto;

import stockflow.Product.ProductStatus;

/* İmmutable bir yapı olarak, Data Transfer işleminde 
sunucu cevaplarını güvenli formatta göstermek için kullanıyoruz */
public record ProductResponse(
    String productName,
    String barcode,
    int stockLevel,
    ProductStatus productStatus
) {} 
    
    

