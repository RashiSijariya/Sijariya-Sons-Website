package org.ss.sijariyasons.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ss.sijariyasons.model.WhatsAppEnquiry;
import java.util.List;

public interface WhatsAppEnquiryRepository extends JpaRepository<WhatsAppEnquiry, String> {
    List<WhatsAppEnquiry> findAllByOrderByCreatedAtDesc();
}
