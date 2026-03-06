package kfu.itis.service;

import kfu.itis.dto.UserDto;
import kfu.itis.dto.UserRequest;
import kfu.itis.mapper.UserMapper;
import kfu.itis.model.User;
import kfu.itis.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository repository;
    private final UserMapper mapper;

    public UserService(UserRepository repository, UserMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<UserDto> getAll() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public UserDto getById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public UserDto create(UserRequest request) {
        User user = mapper.toEntity(request);
        repository.save(user);
        return mapper.toDto(user);
    }

    @Transactional
    public UserDto update(Long id, UserRequest request) {
        User user = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        mapper.updateEntity(request, user);
        repository.update(user);
        return mapper.toDto(user);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(id);
    }
}