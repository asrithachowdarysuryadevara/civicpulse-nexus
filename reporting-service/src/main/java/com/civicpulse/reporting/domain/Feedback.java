package com.civicpulse.reporting.domain;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="report_feedback")
public class Feedback {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Integer rating;
 private String comment; private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public Integer getRating(){return rating;} public void setRating(Integer v){rating=v;}
 public String getComment(){return comment;} public void setComment(String v){comment=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
