package org.ss.sijariyasons.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ss.sijariyasons.model.ConversationLog;
import java.util.List;

public interface ConversationLogRepository extends JpaRepository<ConversationLog, Long> {
    List<ConversationLog> findTop50ByOrderByTimestampDesc();
}
