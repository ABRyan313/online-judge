package com.onlinejudge.service;

import com.onlinejudge.dto.ProblemResponse;
import com.onlinejudge.exception.ProblemNotFoundException;
import com.onlinejudge.exception.TestCaseNotFoundException;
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

    /**
     * Retrieves all problems ordered by their ID in ascending order.
     *
     * @return a list of problem responses without test cases
     */
    public List<ProblemResponse> getAllProblems() {
        return problemRepository.findAllByOrderByIdAsc()
                .stream()
                .map(p -> ProblemResponse.from(p, List.of()))
                .toList();
    }

    /**
     * Retrieves a problem by its ID along with its visible test cases.
     *
     * @param id the ID of the problem to retrieve
     * @return the problem response containing the problem details and visible test cases
     * @throws IllegalArgumentException if no problem exists with the specified ID
     */
    public ProblemResponse getProblemById(Long id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ProblemNotFoundException(
                        "Problem not found with id: " + id));

        List<TestCase> visibleTestCases = testCaseRepository
                .findByProblemIdAndIsHiddenFalseOrderByOrderIndexAsc(id);

        return ProblemResponse.from(problem, visibleTestCases);
    }

    /**
     * Creates and persists a new problem.
     *
     * @param problem the problem to create
     * @return the persisted problem
     */
    public Problem createProblem(Problem problem) {
        return problemRepository.save(problem);
    }

    /**
     * Updates the details of an existing problem.
     *
     * @param id the ID of the problem to update
     * @param updatedProblem the updated problem details
     * @return the updated and persisted problem
     * @throws ProblemNotFoundException if no problem exists with the specified ID
     */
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

    /**
     * Adds a test case to an existing problem.
     *
     * @param problemId the ID of the problem to which the test case belongs
     * @param testCase the test case to add
     * @return the persisted test case
     * @throws IllegalArgumentException if no problem exists with the specified ID
     */
    public TestCase addTestCase(Long problemId, TestCase testCase) {
        problemRepository.findById(problemId)
                .orElseThrow(() -> new ProblemNotFoundException(
                        "Problem not found with id: " + problemId));
        testCase.setProblemId(problemId);
        return testCaseRepository.save(testCase);
    }

    /**
     * Retrieves all test cases belonging to a problem, ordered by their index.
     *
     * @param problemId the ID of the problem whose test cases are to be retrieved
     * @return a list of test cases ordered by their index
     * @throws ProblemNotFoundException if no problem exists with the specified ID
     */
    public List<TestCase> getTestCases(Long problemId) {

        if (!problemRepository.existsById(problemId)) {
            throw new ProblemNotFoundException(
                    "Problem not found with id: " + problemId
            );
        }

        return testCaseRepository.findByProblemIdOrderByOrderIndexAsc(problemId);
    }

    /**
     * Updates an existing test case belonging to a specified problem.
     *
     * @param problemId the ID of the problem to which the test case belongs
     * @param testCaseId the ID of the test case to update
     * @param updatedTestCase the updated test case details
     * @return the updated and persisted test case
     * @throws TestCaseNotFoundException if no test case exists with the specified ID
     * @throws ProblemNotFoundException if the test case does not belong to the specified problem
     */
    public TestCase updateTestCase(
            Long problemId,
            Long testCaseId,
            TestCase updatedTestCase) {

        TestCase testCase = testCaseRepository
                .findById(testCaseId)
                .orElseThrow(() ->
                        new TestCaseNotFoundException(
                                "Test case not found with id: " + testCaseId
                        ));

        if (!testCase.getProblemId().equals(problemId)) {
            throw new ProblemNotFoundException(
                    "Test case does not belong to problem with id: " + problemId);
        }

        testCase.setInput(updatedTestCase.getInput());
        testCase.setExpectedOutput(updatedTestCase.getExpectedOutput());
        testCase.setIsHidden(updatedTestCase.getIsHidden());
        testCase.setOrderIndex(updatedTestCase.getOrderIndex());

        return testCaseRepository.save(testCase);
    }


    /**
     * Deletes an existing test case belonging to a specified problem.
     *
     * @param problemId the ID of the problem to which the test case belongs
     * @param testCaseId the ID of the test case to delete
     * @throws TestCaseNotFoundException if no test case exists with the specified ID
     * @throws ProblemNotFoundException if the test case does not belong to the specified problem
     */
    public void deleteTestCase(Long problemId, Long testCaseId) {

        TestCase testCase = testCaseRepository
                .findById(testCaseId)
                .orElseThrow(() ->
                        new TestCaseNotFoundException(
                                "Test case not found with id: " + testCaseId
                        ));

        if (!testCase.getProblemId().equals(problemId)) {
            throw new ProblemNotFoundException(
                    "Test case does not belong to problem with id: " + problemId);
        }

        testCaseRepository.delete(testCase);
    }
}
