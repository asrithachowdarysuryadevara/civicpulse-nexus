package com.civicpulse.welfare.domain;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDate;
@Entity @Table(name="welfare_scheme") public class WelfareScheme {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
@Column(nullable=false,unique=true) private String code; @Column(nullable=false) private String name; private String department;
private String description; private Integer minAge; private Integer maxAge; private BigDecimal maxAnnualIncome;
private BigDecimal benefitAmount; private LocalDate startDate; private LocalDate endDate; private String status="ACTIVE";
public Long getId(){return id;} public void setId(Long v){id=v;} public String getCode(){return code;} public void setCode(String v){code=v;}
public String getName(){return name;} public void setName(String v){name=v;} public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
public String getDescription(){return description;} public void setDescription(String v){description=v;} public Integer getMinAge(){return minAge;} public void setMinAge(Integer v){minAge=v;}
public Integer getMaxAge(){return maxAge;} public void setMaxAge(Integer v){maxAge=v;} public BigDecimal getMaxAnnualIncome(){return maxAnnualIncome;} public void setMaxAnnualIncome(BigDecimal v){maxAnnualIncome=v;}
public BigDecimal getBenefitAmount(){return benefitAmount;} public void setBenefitAmount(BigDecimal v){benefitAmount=v;} public LocalDate getStartDate(){return startDate;} public void setStartDate(LocalDate v){startDate=v;}
public LocalDate getEndDate(){return endDate;} public void setEndDate(LocalDate v){endDate=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
