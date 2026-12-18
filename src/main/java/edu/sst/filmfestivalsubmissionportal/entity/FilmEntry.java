package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "film_entries")
@Getter
@Setter
@NoArgsConstructor
public class FilmEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String synopsis;

    @ElementCollection
    @CollectionTable(name = "film_entry_tags", joinColumns = @JoinColumn(name = "film_entry_id"))
    @Column(name = "tag")
    private Set<String> tags = new LinkedHashSet<>();

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "filmmaker_id", nullable = false)
    private FilmmakerProfile owner;

    @PrePersist
    @PreUpdate
    private void normalizeTags() {
        if (tags != null) {
            tags = tags.stream()
                    .filter(tag -> tag != null && !tag.trim().isEmpty())
                    .map(tag -> tag.trim().toLowerCase(Locale.ROOT))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        }
    }
}
