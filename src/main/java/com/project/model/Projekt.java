package com.project.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Projekt {

    @JsonProperty("projektId")
    private Integer projektId;

    @JsonProperty("nazwa")
    private String nazwa;

    @JsonProperty("opis")
    private String opis;

    @JsonProperty("dataczasUtworzenia")
    private LocalDateTime dataczasUtworzenia;

    @JsonProperty("dataczasModyfikacji")
    private LocalDateTime dataczasModyfikacji;

    @JsonProperty("dataOddania")
    private LocalDateTime dataOddania;

    @JsonProperty("zadania")
    private List<Zadanie> zadania;

    @JsonProperty("studenci")
    private Set<Student> studenci;
}
