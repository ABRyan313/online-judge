package com.onlinejudge.service;

import com.onlinejudge.dto.CodeforcesResponse;
import com.onlinejudge.model.Problem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProblemImportService {

    private final CodeforcesClient codeforcesClient;
    private final ProblemService problemService;

    /**
     * Imports all Codeforces problems from the Codeforces API.
     * Fetches up to 300 problems, checks for existing problems by external ID,
     * and creates new Problem entities if they do not exist.
     */
    public void importAllCodeforcesProblems() {

        List<CodeforcesResponse.CodeforcesProblem> cfProblems = codeforcesClient.fetchAllProblems();

        cfProblems.stream()
                .limit(300)
                .forEach(cf -> {
                    String externalId = cf.getContestId() + "-" + cf.getIndex();

                    if (problemService.existsByExternalId(externalId)) {
                        return;
                    }

                    Problem problem = Problem.builder()
                            .title(cf.getName())
                            .externalId(externalId)
                            .source("CODEFORCES")
                            .url("https://codeforces.com/problemset/problem/"
                                    + cf.getContestId() + "/" + cf.getIndex())
                            .difficulty(mapDifficulty(cf.getRating()))
                            .timeLimit(2000)   // default (CF API doesn't give TL)
                            .memoryLimit(262144)
                            .build();

                    problemService.createProblem(problem);
                });
    }

    /**
     * Maps the given rating to a Problem.Difficulty level.
     * If rating is null, defaults to MEDIUM.
     * Ratings below 1200 are EASY, 1200-1999 are MEDIUM, 2000+ are HARD.
     *
     * @param rating the rating value from Codeforces, can be null
     * @return the corresponding Problem.Difficulty enum value
     */
    private Problem.Difficulty mapDifficulty(Integer rating) {

        if (rating == null) {
            return Problem.Difficulty.MEDIUM;
        }

        if (rating < 1200) {
            return Problem.Difficulty.EASY;
        }

        if (rating < 2000) {
            return Problem.Difficulty.MEDIUM;
        }

        return Problem.Difficulty.HARD;
    }
}