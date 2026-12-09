package stockflow;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/* JPA daki hazır veritabanı işlemlerine erişmek 
ve uygulamak için JpaRepository classını miras alıyoruz
bu sayede hazır olan ve hızlı veritabanı işlemlerine kolaylıkla erişim sağlıyoruz.*/
public interface ProductRepository extends JpaRepository<Product,Long> {
    
    /* JpaRepository bize hazır olarak id ile nesne bulma özelliğini sunar
    ancak biz ürünlere Primary Key (VT'nin belirlediği id alanı) üzerinden değil
    barkod numarası üzerinden erişmek istiyoruz. 

    JPA bu metot adını yorumlayarak gerekli VT sorgusu oluşturur.
    Yalnız bu işlemi Java alanına göre yorumlar 
    Hibernate de @Column(name = "barcode") eşlemesini kullanır.*/
    Optional<Product> findByBarcodenumber(String barcodenumber);

    
    
}
