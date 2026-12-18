package com.civicpulse.reporting.event;
import com.civicpulse.reporting.service.MetricsService;
import org.springframework.kafka.annotation.KafkaListener; import org.springframework.stereotype.Component;
import java.util.Map;
@Component
public class MetricsEventListener {
 private final MetricsService service;
 public MetricsEventListener(MetricsService s){service=s;}
 @KafkaListener(topics="grievance-filed",groupId="civicpulse-reporting") public void filed(Map<String,Object> m){service.record("GRIEVANCE_FILED",m);}
 @KafkaListener(topics="grievance-escalated",groupId="civicpulse-reporting") public void escalated(Map<String,Object> m){service.record("GRIEVANCE_ESCALATED",m);}
 @KafkaListener(topics="grievance-resolved",groupId="civicpulse-reporting") public void resolved(Map<String,Object> m){service.record("GRIEVANCE_RESOLVED",m);}
 @KafkaListener(topics="application-submitted",groupId="civicpulse-reporting") public void submitted(Map<String,Object> m){service.record("APPLICATION_SUBMITTED",m);}
 @KafkaListener(topics="certificate-issued",groupId="civicpulse-reporting") public void issued(Map<String,Object> m){service.record("CERTIFICATE_ISSUED",m);}
 @KafkaListener(topics="welfare-disbursed",groupId="civicpulse-reporting") public void disbursed(Map<String,Object> m){service.record("WELFARE_DISBURSED",m);}
}
