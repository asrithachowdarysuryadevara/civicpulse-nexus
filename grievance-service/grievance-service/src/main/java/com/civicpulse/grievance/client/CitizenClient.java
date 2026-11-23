
package com.civicpulse.grievance.client;

import com.civicpulse.grievance.exception.ResourceNotFoundException;
import com.civicpulse.grievance.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class CitizenClient {

    private final RestClient restClient;

    public CitizenClient(
            @Value("${civic.citizen-service.url}") String baseUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public CitizenInfo getCitizen(Long citizenId) {
        try {
            return restClient.get()
                    .uri("/api/citizens/{id}", citizenId)
                    .retrieve()
                    .body(CitizenInfo.class);

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException(
                        "Citizen " + citizenId
                                + " is not registered. Register the citizen first.");
            }

            throw new ServiceUnavailableException(
                    "Unable to retrieve citizen details.");

        } catch (ResourceAccessException ex) {
            throw new ServiceUnavailableException(
                    "Citizen Service is not reachable. Is it running on port 8081?");
        }
    }

    public long countCitizens() {
        try {
            Long count = restClient.get()
                    .uri("/api/citizens/count")
                    .retrieve()
                    .body(Long.class);

            return count == null ? 0 : count;

        } catch (Exception ex) {
            throw new ServiceUnavailableException(
                    "Unable to retrieve citizen count.");
        }
    }
}
