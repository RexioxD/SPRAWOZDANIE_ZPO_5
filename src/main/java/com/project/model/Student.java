package com.project.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @JsonProperty("studentId")
    private Integer studentId;

    @JsonProperty("imie")
    private String imie;

    @JsonProperty("nazwisko")
    private String nazwisko;

    @JsonProperty("nrIndeksu")
    private String nrIndeksu;

    @JsonProperty("email")
    private String email;

    @JsonProperty("stacjonarny")
    private Boolean stacjonarny;

    @JsonProperty("projekty")
    private Set<Projekt> projekty;
}
