package com.onlinejudge.controller;

import com.onlinejudge.model.Problem;
import com.onlinejudge.model.TestCase;
import com.onlinejudge.service.ProblemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin operations", description = "API for managing problems and test cases (Admin only)")
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/problems")
public class AdminProblemController {

    private final ProblemService problemService;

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

    @Operation(summary = "Create testcase for a Problem")
    @PostMapping("/{problemId}/testcases")
    public ResponseEntity<TestCase> addTestCase(
            @PathVariable Long problemId,
            @RequestBody TestCase testCase) {
        return ResponseEntity.ok(problemService.addTestCase(problemId, testCase));
    }
}
