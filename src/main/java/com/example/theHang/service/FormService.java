package com.example.theHang.service;

import com.example.theHang.controller.FormController.CreateAnswerRequest;
import com.example.theHang.controller.FormController.CreateFormRequest;
import com.example.theHang.controller.FormController.CreateQuestionRequest;
import com.example.theHang.controller.FormController.UpdateAnswerRequest;
import com.example.theHang.controller.FormController.UpdateFormRequest;
import com.example.theHang.controller.FormController.UpdateQuestionRequest;
import com.example.theHang.dto.AnswerDTO;
import com.example.theHang.dto.FormDTO;
import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.QuestionDTO;
import com.example.theHang.model.Answer;
import com.example.theHang.model.Form;
import com.example.theHang.model.Question;
import com.example.theHang.model.UserProfile;
import com.example.theHang.repository.AnswerRepository;
import com.example.theHang.repository.FormRepository;
import com.example.theHang.repository.QuestionRepository;
import com.example.theHang.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FormService {

    private final FormRepository formRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;

    public FormService(
            FormRepository formRepository,
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            UserRepository userRepository
    ) {
        this.formRepository = formRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.userRepository = userRepository;
    }

    // --- Forms ---

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = "forms",
            key = "'all:' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort.toString()"
    )
    public PageResponse<FormDTO> getForms(Pageable pageable) {
        Page<FormDTO> page = formRepository.findAll(pageable).map(FormDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = "formsSearch",
            key = "(#creatorId == null ? '' : #creatorId) + ':' + (#answererId == null ? '' : #answererId) + ':' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort.toString()"
    )
    public PageResponse<FormDTO> searchForms(Long creatorId, Long answererId, Pageable pageable) {
        Page<Form> page;
        if (creatorId != null && answererId != null) {
            page = formRepository.findByCreator_IdAndAnswerer_Id(creatorId, answererId, pageable);
        } else if (creatorId != null) {
            page = formRepository.findByCreator_Id(creatorId, pageable);
        } else {
            page = formRepository.findByAnswerer_Id(answererId, pageable);
        }
        return PageResponse.from(page.map(FormDTO::fromEntity));
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "formById", key = "#formId")
    public FormDTO getFormById(Long formId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new EntityNotFoundException("Form not found: " + formId));
        return FormDTO.fromEntity(form);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "forms", allEntries = true),
            @CacheEvict(cacheNames = "formsSearch", allEntries = true)
    })
    public FormDTO createForm(CreateFormRequest request) {
        UserProfile creator = userRepository.findById(request.creatorId())
                .orElseThrow(() -> new EntityNotFoundException("Creator user not found: " + request.creatorId()));
        UserProfile answerer = userRepository.findById(request.answererId())
                .orElseThrow(() -> new EntityNotFoundException("Answerer user not found: " + request.answererId()));

        Form form = new Form(creator, answerer);
        Form saved = formRepository.save(form);
        return FormDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "forms", allEntries = true),
            @CacheEvict(cacheNames = "formsSearch", allEntries = true),
            @CacheEvict(cacheNames = "formById", key = "#formId")
    })
    public FormDTO updateForm(Long formId, UpdateFormRequest request) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new EntityNotFoundException("Form not found: " + formId));

        if (request.creatorId() != null) {
            UserProfile creator = userRepository.findById(request.creatorId())
                    .orElseThrow(() -> new EntityNotFoundException("Creator user not found: " + request.creatorId()));
            form.setCreator(creator);
        }
        if (request.answererId() != null) {
            UserProfile answerer = userRepository.findById(request.answererId())
                    .orElseThrow(() -> new EntityNotFoundException("Answerer user not found: " + request.answererId()));
            form.setAnswerer(answerer);
        }

        Form saved = formRepository.save(form);
        return FormDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "forms", allEntries = true),
            @CacheEvict(cacheNames = "formsSearch", allEntries = true),
            @CacheEvict(cacheNames = "formById", key = "#formId")
    })
    public void deleteForm(Long formId) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new EntityNotFoundException("Form not found: " + formId));
        formRepository.delete(form);
    }

    // --- Questions ---

    @Transactional(readOnly = true)
    public List<QuestionDTO> getQuestionsByFormId(Long formId) {
        if (!formRepository.existsById(formId)) {
            throw new EntityNotFoundException("Form not found: " + formId);
        }
        return questionRepository.findByFormId(formId).stream()
                .map(QuestionDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<QuestionDTO> searchQuestions(String query, Pageable pageable) {
        Page<QuestionDTO> page = questionRepository
                .findByQuestionContainingIgnoreCase(query, pageable)
                .map(QuestionDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional
    @CacheEvict(cacheNames = "formById", key = "#formId")
    public QuestionDTO addQuestion(Long formId, CreateQuestionRequest request) {
        Form form = formRepository.findById(formId)
                .orElseThrow(() -> new EntityNotFoundException("Form not found: " + formId));

        Question question = new Question();
        question.setForm(form);
        question.setQuestion(request.question());

        Question saved = questionRepository.save(question);
        return QuestionDTO.fromEntity(saved);
    }

    @Transactional
    @CacheEvict(cacheNames = "formById", key = "#formId")
    public QuestionDTO updateQuestion(Long formId, Long questionId, UpdateQuestionRequest request) {
        Question question = getQuestionInForm(formId, questionId);
        question.setQuestion(request.question());
        Question saved = questionRepository.save(question);
        return QuestionDTO.fromEntity(saved);
    }

    @Transactional
    @CacheEvict(cacheNames = "formById", key = "#formId")
    public void deleteQuestion(Long formId, Long questionId) {
        Question question = getQuestionInForm(formId, questionId);
        questionRepository.delete(question);
    }

    // --- Answers ---

    @Transactional(readOnly = true)
    public List<AnswerDTO> getAnswersByQuestionId(Long formId, Long questionId) {
        getQuestionInForm(formId, questionId);
        return answerRepository.findByQuestionId(questionId).stream()
                .map(AnswerDTO::fromEntity)
                .toList();
    }

    @Transactional
    @CacheEvict(cacheNames = "formById", key = "#formId")
    public AnswerDTO submitAnswer(Long formId, Long questionId, CreateAnswerRequest request) {
        Question question = getQuestionInForm(formId, questionId);
        UserProfile answerer = userRepository.findById(request.answererId())
                .orElseThrow(() -> new EntityNotFoundException("Answerer user not found: " + request.answererId()));

        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setAnswerer(answerer);
        answer.setAnswer(request.answer());

        Answer saved = answerRepository.save(answer);
        return AnswerDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "forms", allEntries = true),
            @CacheEvict(cacheNames = "formById", allEntries = true)
    })
    public AnswerDTO updateAnswer(Long answerId, UpdateAnswerRequest request) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new EntityNotFoundException("Answer not found: " + answerId));
        answer.setAnswer(request.answer());
        Answer saved = answerRepository.save(answer);
        return AnswerDTO.fromEntity(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "forms", allEntries = true),
            @CacheEvict(cacheNames = "formById", allEntries = true)
    })
    public void deleteAnswer(Long answerId) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new EntityNotFoundException("Answer not found: " + answerId));
        answerRepository.delete(answer);
    }

    private Question getQuestionInForm(Long formId, Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new EntityNotFoundException("Question not found: " + questionId));
        if (question.getForm() == null || !formId.equals(question.getForm().getId())) {
            throw new EntityNotFoundException("Question " + questionId + " does not belong");
        }
        return question;
    }
}
