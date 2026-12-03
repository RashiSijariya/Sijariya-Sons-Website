package org.ss.sijariyasons.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ss.sijariyasons.model.ChatSession;

public interface ChatSessionRepository extends JpaRepository<ChatSession, String> {}
