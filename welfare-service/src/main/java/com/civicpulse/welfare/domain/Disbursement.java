package com.civicpulse.welfare.domain;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="disbursement") public class Disbursement {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; private Long beneficiaryId; private Long schemeId;
@Column(nullable=false,precision=12,scale=2) private BigDecimal amount; private String paymentPeriod; private String status="PENDING";
private String reference; private String createdBy; private String approvedBy; private Instant createdAt=Instant.now(); private Instant paidAt;
public Long getId(){return id;} public void setId(Long v){id=v;} public Long getBeneficiaryId(){return beneficiaryId;} public void setBeneficiaryId(Long v){beneficiaryId=v;}
public Long getSchemeId(){return schemeId;} public void setSchemeId(Long v){schemeId=v;} public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
public String getPaymentPeriod(){return paymentPeriod;} public void setPaymentPeriod(String v){paymentPeriod=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
public String getReference(){return reference;} public void setReference(String v){reference=v;} public String getCreatedBy(){return createdBy;} public void setCreatedBy(String v){createdBy=v;}
public String getApprovedBy(){return approvedBy;} public void setApprovedBy(String v){approvedBy=v;} public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
public Instant getPaidAt(){return paidAt;} public void setPaidAt(Instant v){paidAt=v;}
}
