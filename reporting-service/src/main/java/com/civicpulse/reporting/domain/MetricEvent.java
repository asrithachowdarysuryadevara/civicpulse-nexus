package com.civicpulse.reporting.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="report_metric_events")
public class MetricEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String eventType;
 private String referenceId;
 private String department;
 private BigDecimal amount;
 private Integer resolutionHours;
 private Boolean withinSla;
 private LocalDateTime occurredAt;
 public Long getId(){return id;} public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public String getReferenceId(){return referenceId;} public void setReferenceId(String v){referenceId=v;}
 public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
 public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
 public Integer getResolutionHours(){return resolutionHours;} public void setResolutionHours(Integer v){resolutionHours=v;}
 public Boolean getWithinSla(){return withinSla;} public void setWithinSla(Boolean v){withinSla=v;}
 public LocalDateTime getOccurredAt(){return occurredAt;} public void setOccurredAt(LocalDateTime v){occurredAt=v;}
}
