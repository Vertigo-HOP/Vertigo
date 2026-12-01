package org.example.backend.service;

import org.example.backend.dto.LoginRequestDTO;
import org.example.backend.dto.LoginResponseDTO;
import org.example.backend.model.User;
import org.example.backend.repository.IUserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTService jwtService;

    public LoginService(IUserRepository userRepository, PasswordEncoder passwordEncoder, JWTService jWTService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jWTService;
    }

    public LoginResponseDTO login(LoginRequestDTO request){
        User user = userRepository.findByMail(request.mail())
                .orElseThrow(() -> new BadCredentialsException("Invalid mail or password."));

        if(!passwordEncoder.matches(request.password(), user.getPassword())){
            throw new BadCredentialsException("Invalid mail or password.");
        }

        String token = jwtService.generateToken(user.getMail(), user.getRole());

        return new LoginResponseDTO(user.getRole(), user.getName(), token);
    }


}
