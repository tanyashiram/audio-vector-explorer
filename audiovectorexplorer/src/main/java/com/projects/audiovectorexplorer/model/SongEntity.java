package com.projects.audiovectorexplorer.model;

import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "songs")
@Getter
@Setter
@NoArgsConstructor
public class SongEntity {

    @Id
    private String id;

    private String name;
    private String artist;
    private String genre;

    // Stored as a delimited string (e.g. "0.676,0.461,...") rather than a
    // native Postgres array column — see the reasoning above.
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Column(name = "features")
    private String featuresCsv;

    public SongEntity(String id, String name, String artist, String genre, double[] features) {
        this.id = id;
        this.name = name;
        this.artist = artist;
        this.genre = genre;
        setFeatures(features);
    }

    // TODO(you): write getFeatures() -> double[] and setFeatures(double[] features).
    // getFeatures(): split featuresCsv on "," and Double.parseDouble each piece
    // (same pattern as parsing the Kaggle CSV columns).
    // setFeatures(double[] features): build featuresCsv back from the array —
    // String.join(",", ...) needs String pieces, so convert each double first
    // (String.valueOf(d) per element).

    public double[] getFeatures() {
        return java.util.Arrays.stream(featuresCsv.split(","))
                .mapToDouble(Double::parseDouble)
                .toArray();
    }

    public void setFeatures(double[] features) {
        this.featuresCsv = String.join(",", java.util.Arrays.stream(features)
                .mapToObj(String::valueOf)
                .toArray(String[]::new));
    }
}
