package com.civicpulse.reporting.service;
import com.civicpulse.reporting.domain.MetricEvent;
import com.civicpulse.reporting.repository.MetricEventRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal; import java.time.LocalDateTime; import java.util.Map;
@Service
public class MetricsService {
 private final MetricEventRepository repo;
 public MetricsService(MetricEventRepository repo){this.repo=repo;}
 public MetricEvent record(String type, Map<String,Object> data){
  MetricEvent e=new MetricEvent(); e.setEventType(type.toUpperCase().replace('-','_'));
  e.setReferenceId(str(data,"referenceId","id","reference")); e.setDepartment(str(data,"department","category"));
  Object amount=data.getOrDefault("amount",data.get("fee")); if(amount!=null)e.setAmount(new BigDecimal(amount.toString()));
  Object hours=data.getOrDefault("resolutionHours",data.get("hours")); if(hours!=null)e.setResolutionHours(new BigDecimal(hours.toString()).intValue());
  Object sla=data.getOrDefault("withinSla",data.get("resolvedWithinSla")); if(sla!=null)e.setWithinSla(Boolean.valueOf(sla.toString()));
  e.setOccurredAt(LocalDateTime.now()); return repo.save(e);
 }
 private String str(Map<String,Object> m,String... keys){for(String k:keys)if(m.get(k)!=null)return m.get(k).toString();return null;}
}
