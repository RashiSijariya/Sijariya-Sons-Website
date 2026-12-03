package org.ss.sijariyasons.model;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.*;
@Entity @Table(name="customer_orders") public class CustomerOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String customerName; @Column(nullable=false) private String phone; private String address; private String notes;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal total=BigDecimal.ZERO;
 @Column(nullable=false) private String status="RECEIVED"; private Instant createdAt=Instant.now();
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER) private List<OrderItem> items=new ArrayList<>();
 public Long getId(){return id;} public void setId(Long v){id=v;} public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;} public String getPhone(){return phone;} public void setPhone(String v){phone=v;} public String getAddress(){return address;} public void setAddress(String v){address=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;} public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal v){total=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public Instant getCreatedAt(){return createdAt;} public List<OrderItem> getItems(){return items;} public void addItem(OrderItem i){items.add(i);i.setOrder(this);}
}
