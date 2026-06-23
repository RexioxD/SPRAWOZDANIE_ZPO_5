package com.project.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Zadanie {

    @JsonProperty("zadanieId")
    private Integer zadanieId;

    @JsonProperty("nazwa")
    private String nazwa;

    @JsonProperty("kolejnosc")
    private Integer kolejnosc;

    @JsonProperty("opis")
    private String opis;

    @JsonProperty("dataczasDodania")
    private LocalDateTime dataczasDodania;

    @JsonProperty("projekt")
    private Projekt projekt;
}
