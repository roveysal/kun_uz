package com.company.auth;

import com.company.article.views.ViewEntity;
import com.company.article.views.ViewRepository;
import com.company.expections.exp.DuplicateItemException;
import com.company.user.enums.Status;
import com.company.user.UserEntity;
import com.company.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final AuthMapper authMapper;
    private final ViewRepository viewRepository;

    public AuthResp login(AuthDto authDto) {
//        return userRepository
//                .findByEmailAndPassword(authDto.getEmail(), bCryptPasswordEncoder.encode(authDto.getPassword()))
//                .orElseThrow();

        String email = authDto.getEmail();

        UserEntity user = userRepository
                .findByEmailAndVisibilityTrue(email)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found!!!"));

        boolean matches = bCryptPasswordEncoder
                .matches(authDto.getPassword(), user.getPassword());

        if (!matches) {
            throw new RuntimeException("Invalid Password!!!");
        }


        return authMapper.apply( userRepository.save(user)) ;
    }

    public AuthResp register(RegisterDto registerDto) {

        Optional<UserEntity> optionalUser = userRepository
                .findByEmailAndVisibilityTrue(registerDto.getEmail());

        if (optionalUser.isPresent()) {
            throw new DuplicateItemException();
        }

        UserEntity userEntity = new UserEntity();
        userEntity.setName(registerDto.getFullName());
        userEntity.setEmail(registerDto.getEmail());
        userEntity.setPassword(bCryptPasswordEncoder.encode(registerDto.getPassword()));
        userEntity.setRole(registerDto.getRole());
        userEntity.setStatus(Status.REGISTER);

        return authMapper.apply( userRepository.save(userEntity)) ;
    }

    public Page<UserEntity> getAll(int page, int size) {
//        return userRepository.findAll(PageRequest.of(page, size));
        return userRepository.findAll(PageRequest.of(page, size));
    }

    public Page<UserEntity> getAllByVisiblity(int page, int size, boolean visibility) {
//        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Sort sort = Sort.by("createdAt")
                .descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        return
                userRepository
                        .findAllByVisibility(visibility, pageable);
    }

    public ResponseEntity<?> view(UUID userId, UUID articleId) {

        viewRepository.findByUserIdAndArticleId(userId, articleId)
                .ifPresent(v -> {
                    throw  new RuntimeException();
                });

        ViewEntity entiy = new ViewEntity();
        entiy.setArticleId(articleId);
        entiy.setUserId(userId);

        viewRepository.save(entiy);
        return ResponseEntity.ok("SUCCESS");
    }
}
