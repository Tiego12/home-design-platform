package com.homedesign.config;
import com.homedesign.model.Product;
import com.homedesign.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import java.math.BigDecimal;
@Configuration
public class DataLoader {
 @Bean CommandLineRunner seed(ProductRepository products){return args->{
  if(products.count()==0){
   products.save(new Product("Linen Sofa","Living Room","Comfortable three-seat sofa.",new BigDecimal("8999"),"https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=800"));
   products.save(new Product("Oak Coffee Table","Living Room","Minimal oak coffee table.",new BigDecimal("2499"),"https://images.unsplash.com/photo-1499933374294-4584851497cc?w=800"));
   products.save(new Product("Queen Bed","Bedroom","Modern upholstered queen bed.",new BigDecimal("7499"),"https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?w=800"));
   products.save(new Product("Pendant Light","Lighting","Warm contemporary pendant light.",new BigDecimal("1299"),"https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=800"));
   products.save(new Product("Accent Chair","Living Room","Statement chair for a reading corner.",new BigDecimal("3299"),"https://images.unsplash.com/photo-1567538096630-e0c55bd6374c?w=800"));
   products.save(new Product("Indoor Plant","Decor","Greenery to soften your space.",new BigDecimal("399"),"https://images.unsplash.com/photo-1485955900006-10f4d324d411?w=800"));
  }
 };}
}
