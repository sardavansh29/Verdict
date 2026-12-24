package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class FilmmakerProfileService {

    private final FilmmakerProfileRepository filmmakerProfileRepository;

    public FilmmakerProfileService(FilmmakerProfileRepository filmmakerProfileRepository) {
        this.filmmakerProfileRepository = filmmakerProfileRepository;
    }

    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        String email = request.getEmail().trim();
        checkEmailUnique(email, null);

        FilmmakerProfile profile = new FilmmakerProfile();
        profile.setName(request.getName().trim());
        profile.setEmail(email);
        profile.setBio(request.getBio().trim());
        profile.setTags(cleanTags(request.getTags()));

        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> findAll() {
        List<FilmmakerProfile> profiles = filmmakerProfileRepository.findAll();
        return toResponseList(profiles);
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        FilmmakerProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        FilmmakerProfile profile = getProfileOrThrow(id);
        String email = request.getEmail().trim();
        checkEmailUnique(email, id);

        profile.setName(request.getName().trim());
        profile.setEmail(email);
        profile.setBio(request.getBio().trim());
        profile.setTags(cleanTags(request.getTags()));

        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        FilmmakerProfile profile = getProfileOrThrow(id);

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name cannot be blank");
            }
            profile.setName(request.getName().trim());
        }

        if (request.getEmail() != null) {
            if (request.getEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be blank");
            }
            String email = request.getEmail().trim();
            checkEmailUnique(email, id);
            profile.setEmail(email);
        }

        if (request.getBio() != null) {
            if (request.getBio().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bio cannot be blank");
            }
            profile.setBio(request.getBio().trim());
        }

        if (request.getTags() != null) {
            profile.setTags(cleanTags(request.getTags()));
        }

        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag cannot be blank");
        }
        List<FilmmakerProfile> profiles = filmmakerProfileRepository.findDistinctByTag(tag.trim());
        return toResponseList(profiles);
    }

    private FilmmakerProfile getProfileOrThrow(Long id) {
        return filmmakerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    private void checkEmailUnique(String email, Long currentId) {
        Optional<FilmmakerProfile> existing = filmmakerProfileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
    }

    private Set<String> cleanTags(Set<String> tags) {
        if (tags == null || tags.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags cannot be empty");
        }
        Set<String> cleaned = new HashSet<>();
        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag cannot be blank");
            }
            cleaned.add(tag.trim().toLowerCase());
        }
        return cleaned;
    }

    private List<FilmmakerProfileResponse> toResponseList(List<FilmmakerProfile> profiles) {
        List<FilmmakerProfileResponse> responses = new ArrayList<>();
        for (FilmmakerProfile profile : profiles) {
            responses.add(toResponse(profile));
        }
        return responses;
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                new HashSet<>(profile.getTags())
        );
    }
}
