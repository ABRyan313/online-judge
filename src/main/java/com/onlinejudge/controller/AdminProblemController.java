package com.onlinejudge.controller;

import com.onlinejudge.model.Problem;
import com.onlinejudge.model.TestCase;
import com.onlinejudge.service.ProblemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Provides administrative operations for managing programming problems
 * and their associated test cases.
 *
 * <p>All endpoints in this controller are protected by the application's
 * administrative security rules and require the {@code ROLE_ADMIN} authority.</p>
 */

@Tag(name = "Admin operations", description = "API for managing problems and test cases (Admin only)")
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/problems")
public class AdminProblemController {

    private final ProblemService problemService;

    /**
     * Creates a new programming problem.
     *
     * @param problem the problem data to create
     * @return the newly created problem
     */
    @Operation(summary = "Create a new Problem")
    @PostMapping
    public ResponseEntity<Problem> createProblem(@RequestBody Problem problem) {
        return ResponseEntity.ok(problemService.createProblem(problem));
    }

    @Operation(summary = "Update a Problem by id")
    @PutMapping("/{id}")
    public ResponseEntity<Problem> updateProblem(
            @PathVariable Long id,
            @RequestBody Problem problem) {

        return ResponseEntity.ok(problemService.updateProblem(id, problem));
    }

    @Operation(summary = "Delete a Problem by id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProblem(@PathVariable Long id) {

        problemService.deleteProblem(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Creates a test case for the specified problem.
     *
     * @param problemId the ID of the problem to which the test case belongs
     * @param testCase the test case data
     * @return the newly created test case
     */

    @Operation(summary = "Create testcase for a Problem")
    @PostMapping("/{problemId}/testcases")
    public ResponseEntity<TestCase> addTestCase(
            @PathVariable Long problemId,
            @RequestBody TestCase testCase) {
        return ResponseEntity.ok(problemService.addTestCase(problemId, testCase));
    }

    @Operation(summary = "Get all test cases for a Problem")
    @GetMapping("/{problemId}/testcases")
    public ResponseEntity<List<TestCase>> getTestCases(
            @PathVariable Long problemId) {

        return ResponseEntity.ok(
                problemService.getTestCases(problemId)
        );
    }


    @Operation(summary = "Update a test case")
    @PutMapping("/{problemId}/testcases/{testCaseId}")
    public ResponseEntity<TestCase> updateTestCase(
            @PathVariable Long problemId,
            @PathVariable Long testCaseId,
            @RequestBody TestCase testCase) {

        return ResponseEntity.ok(
                problemService.updateTestCase(
                        problemId,
                        testCaseId,
                        testCase
                )
        );
    }


    @Operation(summary = "Delete a test case")
    @DeleteMapping("/{problemId}/testcases/{testCaseId}")
    public ResponseEntity<Void> deleteTestCase(
            @PathVariable Long problemId,
            @PathVariable Long testCaseId) {

        problemService.deleteTestCase(
                problemId,
                testCaseId
        );

        return ResponseEntity.noContent().build();
    }
}
