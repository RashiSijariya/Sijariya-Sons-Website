package org.ss.sijariyasons.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ss.sijariyasons.model.FaqEntry;
import java.util.List;

public interface FaqRepository extends JpaRepository<FaqEntry, Long> {
    List<FaqEntry> findByActiveTrue();
}
