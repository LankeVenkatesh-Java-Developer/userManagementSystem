package com.ashokit.usermanagementsystem.security;

import com.ashokit.usermanagementsystem.entity.Counsellor;
import com.ashokit.usermanagementsystem.repository.CounsellorRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final CounsellorRepository counsellorRepository;

    public CustomUserDetailsService(CounsellorRepository counsellorRepository) {
        this.counsellorRepository = counsellorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Counsellor counsellor = counsellorRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Counsellor not found: " + email));
        return new CustomUserDetails(counsellor);
    }
}
