package org.ss.sijariyasons.model;

import jakarta.persistence.*;

@Entity
@Table(name = "approved_faqs")
public class FaqEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String keywords; // comma-separated trigger keywords

    @Column(nullable = false, length = 500)
    private String question;

    @Column(nullable = false, length = 1500)
    private String approvedAnswer;

    private boolean active = true;

    public FaqEntry() {}

    public FaqEntry(String category, String keywords, String question, String approvedAnswer) {
        this.category = category;
        this.keywords = keywords;
        this.question = question;
        this.approvedAnswer = approvedAnswer;
    }

    public Long getId() { return id; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getKeywords() { return keywords; }
    public void setKeywords(String keywords) { this.keywords = keywords; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getApprovedAnswer() { return approvedAnswer; }
    public void setApprovedAnswer(String approvedAnswer) { this.approvedAnswer = approvedAnswer; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
