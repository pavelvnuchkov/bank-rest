package com.test.Bank_REST.config.jwt;

import com.test.Bank_REST.dto.ExceptionDto;
import com.test.Bank_REST.entity.UserData;
import com.test.Bank_REST.exception.IncorrectParametersException;
import com.test.Bank_REST.repository.UserDataRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserPrincipalService implements UserDetailsService {

    private final UserDataRepository userDataRepository;

    public UserPrincipalService(UserDataRepository userDataRepository) {
        this.userDataRepository = userDataRepository;
    }

    @Override
    public UserPrincipal loadUserByUsername(String username) throws UsernameNotFoundException {
        UserData userData = userDataRepository.findByLogin(username)
                .orElseThrow(() -> new IncorrectParametersException(new ExceptionDto(21, "Invalid username")));
        UserPrincipal userPrincipal = new UserPrincipal();
        userPrincipal.setLogin(userData.getLogin());
        userPrincipal.setPassword(userData.getPassword());
        userPrincipal.setRole(userData.getRole());
        userPrincipal.setStatus(userData.getStatus());
        userPrincipal.setName(userData.getUserName());
        userPrincipal.setSurname(userData.getSurname());
        return userPrincipal;
    }
}
