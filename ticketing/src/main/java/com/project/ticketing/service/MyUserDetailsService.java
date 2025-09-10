package com.project.ticketing.service;

import com.project.ticketing.entity.User;
import com.project.ticketing.entity.UserPrincipal;
import com.project.ticketing.repository.UsersRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class MyUserDetailsService implements UserDetailsService {

    private final UsersRepo usersRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = usersRepository.findByEmail(email);
        if(user == null){
            throw new UsernameNotFoundException("User not found");
        };
        return new UserPrincipal(user);
    }
}
