package com.onlinejudge.controller;

import com.onlinejudge.dto.ProblemResponse;
import com.onlinejudge.model.Problem;
import com.onlinejudge.model.TestCase;
import com.onlinejudge.service.ProblemImportService;
import com.onlinejudge.service.ProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProblemController {

    private final ProblemService problemService;
    private final ProblemImportService problemImportService;

    @GetMapping
    public ResponseEntity<List<ProblemResponse>> getAllProblems() {
        return ResponseEntity.ok(problemService.getAllProblems());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProblemResponse> getProblemById(@PathVariable Long id) {
        return ResponseEntity.ok(problemService.getProblemById(id));
    }

    @PostMapping
    public ResponseEntity<Problem> createProblem(@RequestBody Problem problem) {
        return ResponseEntity.ok(problemService.createProblem(problem));
    }

    /**
     * Imports all problems from Codeforces.
     *
     * This method triggers the import of all available problems from the Codeforces platform
     * using the ProblemImportService. Upon successful import, it returns a confirmation message.
     *
     * @return a ResponseEntity containing a success message
     */
    @PostMapping("/import/codeforces")
    public ResponseEntity<String> importCodeforcesProblems() {

        problemImportService.importAllCodeforcesProblems();

        return ResponseEntity.ok("Codeforces problems imported successfully");
    }

    /**
     * Redirects to the external URL of the specified problem.
     *
     * @param id the ID of the problem
     * @return a ResponseEntity with a redirect status to the external URL
     * @throws RuntimeException if the problem does not have an external URL
     */
    @GetMapping("/{id}/external")
    public ResponseEntity<Void> redirectToExternal(@PathVariable Long id) {

        ProblemResponse problem = problemService.getProblemById(id);

        if (problem.getUrl() == null) {
            throw new RuntimeException("This problem is not external");
        }

        return ResponseEntity
                .status(302)
                .header("Location", problem.getUrl())
                .build();
    }


    @PostMapping("/{problemId}/testcases")
    public ResponseEntity<TestCase> addTestCase(
            @PathVariable Long problemId,
            @RequestBody TestCase testCase) {
        return ResponseEntity.ok(problemService.addTestCase(problemId, testCase));
    }
}
