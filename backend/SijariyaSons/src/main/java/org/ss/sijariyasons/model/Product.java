package org.ss.sijariyasons.model;
import jakarta.persistence.*; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="products") public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank @Size(max=120) private String name;
 @Size(max=1000) private String description;
 @NotNull @DecimalMin("0.01") @Column(precision=12,scale=2) private BigDecimal price;
 @Size(max=1000) private String imageUrl;
 @NotBlank @Size(max=80) private String category;
 @Min(0) private int stock=0; private boolean active=true; private Instant createdAt=Instant.now();
 public Product(){} public Long getId(){return id;} public void setId(Long v){id=v;} public String getName(){return name;} public void setName(String v){name=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;} public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;} public String getCategory(){return category;} public void setCategory(String v){category=v;} public int getStock(){return stock;} public void setStock(int v){stock=v;} public boolean isActive(){return active;} public void setActive(boolean v){active=v;} public Instant getCreatedAt(){return createdAt;}
}
