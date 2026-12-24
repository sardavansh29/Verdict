package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class FilmEntryService {

    private final FilmEntryRepository filmEntryRepository;
    private final FilmmakerProfileRepository filmmakerProfileRepository;

    public FilmEntryService(FilmEntryRepository filmEntryRepository,
                            FilmmakerProfileRepository filmmakerProfileRepository) {
        this.filmEntryRepository = filmEntryRepository;
        this.filmmakerProfileRepository = filmmakerProfileRepository;
    }

    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        FilmmakerProfile owner = getOwnerOrThrow(request.getOwnerId());

        FilmEntry entry = new FilmEntry();
        entry.setTitle(request.getTitle().trim());
        entry.setSynopsis(request.getSynopsis().trim());
        entry.setTags(cleanTags(request.getTags()));
        entry.setOwner(owner);

        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findAll() {
        List<FilmEntry> entries = filmEntryRepository.findAll();
        return toResponseList(entries);
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        FilmEntry entry = getEntryOrThrow(id);
        return toResponse(entry);
    }

    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        FilmEntry entry = getEntryOrThrow(id);
        FilmmakerProfile owner = getOwnerOrThrow(request.getOwnerId());

        entry.setTitle(request.getTitle().trim());
        entry.setSynopsis(request.getSynopsis().trim());
        entry.setTags(cleanTags(request.getTags()));
        entry.setOwner(owner);

        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        FilmEntry entry = getEntryOrThrow(id);

        if (request.getTitle() != null) {
            if (request.getTitle().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be blank");
            }
            entry.setTitle(request.getTitle().trim());
        }

        if (request.getSynopsis() != null) {
            if (request.getSynopsis().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Synopsis cannot be blank");
            }
            entry.setSynopsis(request.getSynopsis().trim());
        }

        if (request.getTags() != null) {
            entry.setTags(cleanTags(request.getTags()));
        }

        if (request.getOwnerId() != null) {
            FilmmakerProfile owner = getOwnerOrThrow(request.getOwnerId());
            entry.setOwner(owner);
        }

        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag cannot be blank");
        }
        List<FilmEntry> entries = filmEntryRepository.findDistinctByTag(tag.trim());
        return toResponseList(entries);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        getOwnerOrThrow(ownerId);
        List<FilmEntry> entries = filmEntryRepository.findByOwner_Id(ownerId);
        return toResponseList(entries);
    }

    private FilmEntry getEntryOrThrow(Long id) {
        return filmEntryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
    }

    private FilmmakerProfile getOwnerOrThrow(Long ownerId) {
        return filmmakerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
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

    private List<FilmEntryResponse> toResponseList(List<FilmEntry> entries) {
        List<FilmEntryResponse> responses = new ArrayList<>();
        for (FilmEntry entry : entries) {
            responses.add(toResponse(entry));
        }
        return responses;
    }

    private FilmEntryResponse toResponse(FilmEntry entry) {
        return new FilmEntryResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getSynopsis(),
                new HashSet<>(entry.getTags()),
                entry.getOwner().getId()
        );
    }
}
