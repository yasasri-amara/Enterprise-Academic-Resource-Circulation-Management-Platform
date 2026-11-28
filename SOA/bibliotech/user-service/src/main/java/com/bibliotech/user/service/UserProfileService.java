package com.bibliotech.user.service;

import com.bibliotech.user.dto.UserProfileRequest;
import com.bibliotech.user.dto.UserProfileResponse;
import com.bibliotech.user.entity.UserProfile;
import com.bibliotech.user.exception.ConflictException;
import com.bibliotech.user.exception.NotFoundException;
import com.bibliotech.user.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserProfileService {

    private final UserProfileRepository repository;

    public UserProfileService(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UserProfileResponse create(UserProfileRequest request) {
        if (repository.existsByUserId(request.userId())) {
            throw new ConflictException("Profile already exists for userId: " + request.userId());
        }
        if (repository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered: " + request.email());
        }
        UserProfile profile = new UserProfile(
                request.userId(), request.fullName(), request.email(), request.phone(),
                request.department(), request.studentId(), request.role(), request.yearOfStudy()
        );
        return UserProfileResponse.from(repository.save(profile));
    }

    public List<UserProfileResponse> getAll() {
        return repository.findAll().stream().map(UserProfileResponse::from).toList();
    }

    public UserProfileResponse getById(Long id) {
        return UserProfileResponse.from(findOrThrow(id));
    }

    public UserProfileResponse getByUserId(String userId) {
        return repository.findByUserId(userId)
                .map(UserProfileResponse::from)
                .orElseThrow(() -> new NotFoundException("Profile not found for userId: " + userId));
    }

    @Transactional
    public UserProfileResponse update(Long id, UserProfileRequest request) {
        UserProfile profile = findOrThrow(id);
        // Check email conflict (excluding current profile)
        repository.findByEmail(request.email())
                .filter(p -> !p.getId().equals(id))
                .ifPresent(p -> { throw new ConflictException("Email already registered: " + request.email()); });

        profile.setFullName(request.fullName());
        profile.setEmail(request.email());
        profile.setPhone(request.phone());
        profile.setDepartment(request.department());
        profile.setStudentId(request.studentId());
        profile.setRole(request.role());
        profile.setYearOfStudy(request.yearOfStudy());
        return UserProfileResponse.from(repository.save(profile));
    }

    @Transactional
    public void delete(Long id) {
        UserProfile profile = findOrThrow(id);
        repository.delete(profile);
    }

    private UserProfile findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("User profile not found with id: " + id));
    }
}
