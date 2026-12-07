
package com.civicpulse.service_management_service.repository;

import com.civicpulse.service_management_service.entity.ServiceApplication;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<ServiceApplication, Long> {

}
