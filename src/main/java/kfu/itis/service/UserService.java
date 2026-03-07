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

    public List<UserDto> findAll() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public UserDto findById(long id) {
        return mapper.toDto(repository.findById(id).get());
    }

    public UserDto save(UserRequest request) {
        return mapper.toDto(repository.save(mapper.toEntity(request)));
    }

    public UserDto update(long id, UserRequest request) {
        if (repository.findById(id).isPresent()) {
            return mapper.toDto(repository.save(mapper.toEntity(request)));
        }
    }

    public void delete(long id) {
        repository.delete(id);
    }

    public UserDto findByUsername(String username) {
        return mapper.toDto(repository.findByUsername(username).get());
    }
}