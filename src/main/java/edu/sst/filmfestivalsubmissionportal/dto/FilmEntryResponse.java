package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.Set;

public class FilmEntryResponse {

    private Long id;
    private String title;
    private String synopsis;
    private Set<String> tags;
    private Long ownerId;

    public FilmEntryResponse() {
    }

    public FilmEntryResponse(Long id, String title, String synopsis, Set<String> tags, Long ownerId) {
        this.id = id;
        this.title = title;
        this.synopsis = synopsis;
        this.tags = tags;
        this.ownerId = ownerId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
