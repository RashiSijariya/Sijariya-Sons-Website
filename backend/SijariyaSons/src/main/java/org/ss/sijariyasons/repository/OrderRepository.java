package org.ss.sijariyasons.repository;
import org.springframework.data.jpa.repository.JpaRepository; import org.ss.sijariyasons.model.CustomerOrder;
public interface OrderRepository extends JpaRepository<CustomerOrder,Long>{}
