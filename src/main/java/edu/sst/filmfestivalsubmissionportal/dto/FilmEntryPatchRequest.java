package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Positive;

import java.util.Set;

public class FilmEntryPatchRequest {

    private String title;

    private String synopsis;

    private Set<String> tags;

    @Positive
    private Long ownerId;

    public FilmEntryPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
