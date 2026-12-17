package org.example.backend.service;

import org.example.backend.dto.UserRequestDTO;
import org.example.backend.dto.UserResponseDTO;
import org.example.backend.exception.ResourceNotFoundException;
import org.example.backend.model.User;
import org.example.backend.repository.IUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

@Service
public class UserService {

    private final IUserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(IUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponseDTO createUser(UserRequestDTO request){
        User user = new User();
        user.setMail(request.mail());
        user.setName(request.name());
        user.setPassword(request.password());
        user.setRole(request.role());

        validateMail(user.getMail());
        validatePassword(user.getPassword());

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User createdUser = userRepository.save(user);

        return new UserResponseDTO(createdUser.getUserId(),
                createdUser.getMail(),
                createdUser.getName(),
                createdUser.getRole());
    }

    public void validateMail(String mail){
        if(userRepository.findByMail(mail).isPresent()){
            throw new IllegalArgumentException("Mail is already registered!");
        }
    }

    public void validatePassword(String password){
        if(password == null || password.length() < 8){
            throw new IllegalArgumentException("Password must be at least 8 characters long");
        }

        boolean containsUppercase = password.chars().anyMatch(c -> Character.isUpperCase(c));
        boolean containsDigit = password.chars().anyMatch(c -> Character.isDigit(c));

        if(!containsUppercase || !containsDigit){
            throw new IllegalArgumentException("Password must contain at least one uppercase and one number");
        }
    }

    public List<UserResponseDTO> readAllUsers(){
        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponseDTO(
                        user.getUserId(), user.getMail(), user.getName(),user.getRole()
                )).toList();
    }

    public void deleteUser(Integer userId){
        User userToDelete = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("User is not authenticated");
        }

        String authenticatedMail = authentication.getName();

        User authenticatedUser = userRepository.findByMail(authenticatedMail).orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found with mail: " + authenticatedMail));

        if(authenticatedUser.getUserId().equals(userId)){
            throw new AccessDeniedException("You cannot delete your own account");
        }

        userRepository.delete(userToDelete);
    }

}
