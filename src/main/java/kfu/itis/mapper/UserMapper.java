//package kfu.itis.mapper;
//
//import kfu.itis.dto.UserDto;
//import kfu.itis.dto.UserRequest;
//import kfu.itis.model.User;
//import org.springframework.stereotype.Component;
//
//@Component
//public class UserMapper {
//
//    public UserDto toDto(User user) {
//        UserDto dto = new UserDto();
//        dto.setId(user.getId());
//        dto.setUsername(user.getUsername());
//        return dto;
//    }
//
//    public User toEntity(UserRequest request) {
//        User user = new User();
//        user.setUsername(request.getUsername());
//        user.setPassword(request.getPassword());
//        return user;
//    }
//
//    public void updateEntity(UserRequest request, User user) {
//        if (request.getUsername() != null) {
//            user.setUsername(request.getUsername());
//        }
//        if (request.getPassword() != null) {
//            user.setPassword(request.getPassword());
//        }
//    }
//}