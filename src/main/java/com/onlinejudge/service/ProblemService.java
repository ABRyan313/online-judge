package com.onlinejudge.service;

import com.onlinejudge.dto.ProblemResponse;
import com.onlinejudge.exception.ProblemNotFoundException;
import com.onlinejudge.model.Problem;
import com.onlinejudge.model.TestCase;
import com.onlinejudge.repository.ProblemRepository;
import com.onlinejudge.repository.TestCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;

    public List<ProblemResponse> getAllProblems() {
        return problemRepository.findAllByOrderByIdAsc()
                .stream()
                .map(p -> ProblemResponse.from(p, List.of()))
                .toList();
    }

    public ProblemResponse getProblemById(Long id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + id));
        
        List<TestCase> visibleTestCases = testCaseRepository
                .findByProblemIdAndIsHiddenFalseOrderByOrderIndexAsc(id);
        
        return ProblemResponse.from(problem, visibleTestCases);
    }

    public Problem createProblem(Problem problem) {
        return problemRepository.save(problem);
    }

    public Problem updateProblem(Long id, Problem updatedProblem) {

        Problem existingProblem = problemRepository.findById(id)
                .orElseThrow(() ->
                        new ProblemNotFoundException("Problem not found with id: " + id));

        existingProblem.setTitle(updatedProblem.getTitle());
        existingProblem.setDescription(updatedProblem.getDescription());
        existingProblem.setDifficulty(updatedProblem.getDifficulty());
        existingProblem.setTimeLimit(updatedProblem.getTimeLimit());
        existingProblem.setMemoryLimit(updatedProblem.getMemoryLimit());

        return problemRepository.save(existingProblem);
    }

    public void deleteProblem(Long id) {

        Problem problem = problemRepository.findById(id)
                .orElseThrow(() ->
                        new ProblemNotFoundException("Problem not found with id: " + id));

        problemRepository.delete(problem);
    }

    public TestCase addTestCase(Long problemId, TestCase testCase) {
        problemRepository.findById(problemId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + problemId));
        testCase.setProblemId(problemId);
        return testCaseRepository.save(testCase);
    }
}
