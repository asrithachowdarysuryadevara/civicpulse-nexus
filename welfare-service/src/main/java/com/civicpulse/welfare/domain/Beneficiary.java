package com.civicpulse.welfare.domain;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="beneficiary",uniqueConstraints=@UniqueConstraint(columnNames={"scheme_id","citizen_id"})) public class Beneficiary {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(name="scheme_id",nullable=false) private Long schemeId;
@Column(name="citizen_id",nullable=false) private Long citizenId; @Column(name="citizen_name",nullable=false) private String citizenName;
@Column(name="declared_income",nullable=false,precision=12,scale=2) private BigDecimal declaredIncome; private Integer age;
private String ward; private String status="ACTIVE"; private String rejectionReason; private Instant enrolledAt=Instant.now();
public Long getId(){return id;} public void setId(Long v){id=v;} public Long getSchemeId(){return schemeId;} public void setSchemeId(Long v){schemeId=v;}
public Long getCitizenId(){return citizenId;} public void setCitizenId(Long v){citizenId=v;} public String getCitizenName(){return citizenName;} public void setCitizenName(String v){citizenName=v;}
public BigDecimal getDeclaredIncome(){return declaredIncome;} public void setDeclaredIncome(BigDecimal v){declaredIncome=v;} public Integer getAge(){return age;} public void setAge(Integer v){age=v;}
public String getWard(){return ward;} public void setWard(String v){ward=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
public String getRejectionReason(){return rejectionReason;} public void setRejectionReason(String v){rejectionReason=v;} public Instant getEnrolledAt(){return enrolledAt;} public void setEnrolledAt(Instant v){enrolledAt=v;}
}
