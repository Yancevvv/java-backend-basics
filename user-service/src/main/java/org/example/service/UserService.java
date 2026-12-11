package org.example.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.example.dto.UserRequest;
import org.example.dto.UserResponse;
import org.example.kafka.UserEventProducer;
import org.example.mapper.UserMapper;
import org.example.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private static final String KAFKA_CB = "kafkaPublisher";

    private final UserRepository userRepository;
    private final UserEventProducer eventProducer;

    @Value("${app.greeting:Добро пожаловать}")
    private String greeting;

    public UserService(UserRepository userRepository, UserEventProducer eventProducer) {
        this.userRepository = userRepository;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        var saved = userRepository.save(UserMapper.toEntity(request));

        publishCreationEvent(saved.getEmail(), saved.getName());

        return UserMapper.toResponse(saved);
    }

    @CircuitBreaker(name = KAFKA_CB, fallbackMethod = "fallbackPublishCreation")
    public void publishCreationEvent(String email, String name) {
        eventProducer.sendUserCreated(email, name);
        log.info("Событие CREATE отправлено в Kafka для {}", email);
    }

    private void fallbackPublishCreation(String email, String name, Throwable t) {
        log.warn("⚡ Circuit Breaker сработал! Kafka недоступна. " +
                        "Событие для {} будет отправлено позже. Причина: {}",
                email, t.getMessage());
    }

    public Optional<UserResponse> findById(Long id) {
        return userRepository.findById(id).map(UserMapper::toResponse);
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        var existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        UserMapper.updateEntity(existing, request);
        return UserMapper.toResponse(existing);
    }

    @Transactional
    @CircuitBreaker(name = KAFKA_CB, fallbackMethod = "fallbackPublishDeletion")
    public void delete(Long id) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        eventProducer.sendUserDeleted(user.getEmail());
        userRepository.deleteById(id);
    }

    private void fallbackPublishDeletion(Long id, Throwable t) {
        log.warn("⚡ Не удалось отправить событие DELETE для userId={}: {}", id, t.getMessage());
    }

    public String getGreeting() {
        return greeting;
    }
}