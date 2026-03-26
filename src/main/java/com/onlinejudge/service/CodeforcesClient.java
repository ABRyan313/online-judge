package com.onlinejudge.service;


import com.onlinejudge.dto.CodeforcesResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * Service class for interacting with the Codeforces API.
 * Provides methods to fetch problems from the Codeforces problem set.
 */
@Service
@RequiredArgsConstructor
public class CodeforcesClient {

    private final WebClient webClient;

    public List<CodeforcesResponse.CodeforcesProblem> fetchAllProblems() {

        CodeforcesResponse response = webClient
                .get()
                .uri("/problemset.problems")
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(CodeforcesResponse.class)
                .block();   // convert reactive → normal

        if (response == null || !"OK".equals(response.getStatus())) {
            throw new RuntimeException("Failed to fetch Codeforces problems");
        }

        return response.getResult().getProblems();
    }
}
