package com.example.theHang.controller;

import com.example.theHang.dto.AnswerDTO;
import com.example.theHang.dto.FormDTO;
import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.QuestionDTO;
import com.example.theHang.service.FormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/forms")
@Validated
@Tag(name = "Forms & Q&A", description = "Manage friend questionnaires, questions, and answers")
public class FormController {

    private final FormService formService;

    public FormController(FormService formService) {
        this.formService = formService;
    }

    // --- Forms ---

    @Operation(
            summary = "List and filter forms",
            description = "Supports pagination, multi-column sorting (e.g. ?sort=id,desc), and optional creator/answerer filters."
    )
    @GetMapping
    public ResponseEntity<PageResponse<FormDTO>> getForms(
            @Parameter(description = "Filter by creator user ID")
            @RequestParam(required = false) Long creatorId,
            @Parameter(description = "Filter by answerer user ID")
            @RequestParam(required = false) Long answererId,
            @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        if (creatorId == null && answererId == null) {
            return ResponseEntity.ok(formService.getForms(pageable));
        }
        return ResponseEntity.ok(formService.searchForms(creatorId, answererId, pageable));
    }

    @Operation(summary = "Get a form by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Form found"),
            @ApiResponse(responseCode = "404", description = "Form not found")
    })
    @GetMapping("/{formId}")
    public ResponseEntity<FormDTO> getFormById(
            @PathVariable("formId") @Positive Long formId
    ) {
        return ResponseEntity.ok(formService.getFormById(formId));
    }

    @Operation(summary = "Create a friend questionnaire form")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Form created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "404", description = "Creator or answerer not found")
    })
    @PostMapping
    public ResponseEntity<FormDTO> createForm(
            @Valid @RequestBody CreateFormRequest request
    ) {
        FormDTO created = formService.createForm(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update form participants")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Form updated"),
            @ApiResponse(responseCode = "404", description = "Form or user not found")
    })
    @PatchMapping("/{formId}")
    public ResponseEntity<FormDTO> updateForm(
            @PathVariable("formId") @Positive Long formId,
            @Valid @RequestBody UpdateFormRequest request
    ) {
        return ResponseEntity.ok(formService.updateForm(formId, request));
    }

    @Operation(summary = "Delete a form")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Form deleted"),
            @ApiResponse(responseCode = "404", description = "Form not found")
    })
    @DeleteMapping("/{formId}")
    public ResponseEntity<Void> deleteForm(
            @PathVariable("formId") @Positive Long formId
    ) {
        formService.deleteForm(formId);
        return ResponseEntity.noContent().build();
    }

    // --- Questions ---

    @Operation(summary = "List questions for a form")
    @GetMapping("/{formId}/questions")
    public ResponseEntity<List<QuestionDTO>> getQuestions(
            @PathVariable("formId") @Positive Long formId
    ) {
        return ResponseEntity.ok(formService.getQuestionsByFormId(formId));
    }

    @Operation(summary = "Search questions by text")
    @GetMapping("/questions/search")
    public ResponseEntity<PageResponse<QuestionDTO>> searchQuestions(
            @RequestParam("q") @NotBlank String query,
            @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(formService.searchQuestions(query, pageable));
    }

    @Operation(summary = "Add a question to a form")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Question created"),
            @ApiResponse(responseCode = "404", description = "Form not found")
    })
    @PostMapping("/{formId}/questions")
    public ResponseEntity<QuestionDTO> addQuestion(
            @PathVariable("formId") @Positive Long formId,
            @Valid @RequestBody CreateQuestionRequest request
    ) {
        QuestionDTO created = formService.addQuestion(formId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update a question")
    @PatchMapping("/{formId}/questions/{questionId}")
    public ResponseEntity<QuestionDTO> updateQuestion(
            @PathVariable("formId") @Positive Long formId,
            @PathVariable("questionId") @Positive Long questionId,
            @Valid @RequestBody UpdateQuestionRequest request
    ) {
        return ResponseEntity.ok(formService.updateQuestion(formId, questionId, request));
    }

    @Operation(summary = "Delete a question")
    @DeleteMapping("/{formId}/questions/{questionId}")
    public ResponseEntity<Void> deleteQuestion(
            @PathVariable("formId") @Positive Long formId,
            @PathVariable("questionId") @Positive Long questionId
    ) {
        formService.deleteQuestion(formId, questionId);
        return ResponseEntity.noContent().build();
    }

    // --- Answers ---

    @Operation(summary = "List answers for a question")
    @GetMapping("/{formId}/questions/{questionId}/answers")
    public ResponseEntity<List<AnswerDTO>> getAnswers(
            @PathVariable("formId") @Positive Long formId,
            @PathVariable("questionId") @Positive Long questionId
    ) {
        return ResponseEntity.ok(formService.getAnswersByQuestionId(formId, questionId));
    }

    @Operation(summary = "Submit an answer to a question")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Answer created"),
            @ApiResponse(responseCode = "404", description = "Form, question, or answerer not found")
    })
    @PostMapping("/{formId}/questions/{questionId}/answers")
    public ResponseEntity<AnswerDTO> submitAnswer(
            @PathVariable("formId") @Positive Long formId,
            @PathVariable("questionId") @Positive Long questionId,
            @Valid @RequestBody CreateAnswerRequest request
    ) {
        AnswerDTO created = formService.submitAnswer(formId, questionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update an answer")
    @PatchMapping("/answers/{answerId}")
    public ResponseEntity<AnswerDTO> updateAnswer(
            @PathVariable("answerId") @Positive Long answerId,
            @Valid @RequestBody UpdateAnswerRequest request
    ) {
        return ResponseEntity.ok(formService.updateAnswer(answerId, request));
    }

    @Operation(summary = "Delete an answer")
    @DeleteMapping("/answers/{answerId}")
    public ResponseEntity<Void> deleteAnswer(
            @PathVariable("answerId") @Positive Long answerId
    ) {
        formService.deleteAnswer(answerId);
        return ResponseEntity.noContent().build();
    }

    @Schema(description = "Request payload for creating a form")
    public record CreateFormRequest(
            @NotNull Long creatorId,
            @NotNull Long answererId
    ) {}

    @Schema(description = "Request payload for updating form participants")
    public record UpdateFormRequest(
            Long creatorId,
            Long answererId
    ) {}

    @Schema(description = "Request payload for creating a question")
    public record CreateQuestionRequest(
            @NotBlank @Size(max = 500) String question
    ) {}

    @Schema(description = "Request payload for updating a question")
    public record UpdateQuestionRequest(
            @NotBlank @Size(max = 500) String question
    ) {}

    @Schema(description = "Request payload for submitting an answer")
    public record CreateAnswerRequest(
            @NotNull @Positive Long answererId,
            @NotBlank @Size(max = 1000) String answer
    ) {}

    @Schema(description = "Request payload for updating an answer")
    public record UpdateAnswerRequest(
            @NotBlank @Size(max = 1000) String answer
    ) {}
}

