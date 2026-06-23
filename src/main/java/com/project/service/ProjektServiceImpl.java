package com.project.service;

import com.project.model.Projekt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Service
public class ProjektServiceImpl implements ProjektService {

    private static final Logger logger = LoggerFactory.getLogger(ProjektServiceImpl.class);

    private static final String ENDPOINT = "/api/projekty";

    private final RestClient restClient;
    private final ServiceUtil serviceUtil;

    public ProjektServiceImpl(RestClient restClient) {
        this.restClient = restClient;
        this.serviceUtil = new ServiceUtil(restClient);
    }

    @Override
    public Optional<Projekt> getProjekt(Integer projektId) {
        logger.debug("Pobieranie projektu o id: {}", projektId);
        try {
            Projekt projekt = restClient.get()
                .uri(ENDPOINT + "/{id}", projektId)
                .retrieve()
                .body(Projekt.class);
            return Optional.ofNullable(projekt);
        } catch (Exception e) {
            logger.warn("Nie znaleziono projektu o id: {}", projektId);
            return Optional.empty();
        }
    }

    @Override
    public Projekt setProjekt(Projekt projekt) {
        if (projekt.getProjektId() == null) {
            logger.info("Tworzenie nowego projektu: {}", projekt.getNazwa());
            return restClient.post()
                .uri(ENDPOINT)
                .body(projekt)
                .retrieve()
                .body(Projekt.class);
        } else {
            logger.info("Aktualizacja projektu o id: {}", projekt.getProjektId());
            return restClient.put()
                .uri(ENDPOINT + "/{id}", projekt.getProjektId())
                .body(projekt)
                .retrieve()
                .body(Projekt.class);
        }
    }

    @Override
    public void deleteProjekt(Integer projektId) {
        logger.info("Usuwanie projektu o id: {}", projektId);
        restClient.delete()
            .uri(ENDPOINT + "/{id}", projektId)
            .retrieve()
            .toBodilessEntity();
    }

    @Override
    public Page<Projekt> getProjekty(Pageable pageable) {
        logger.debug("Pobieranie projektów, strona: {}", pageable.getPageNumber());
        String uri = serviceUtil.buildUri(ENDPOINT, pageable);
        return serviceUtil.getPage(uri, new ParameterizedTypeReference<RestResponsePage<Projekt>>() {});
    }

    @Override
    public Page<Projekt> searchByNazwa(String nazwa, Pageable pageable) {
        logger.debug("Wyszukiwanie projektów po nazwie: {}", nazwa);
        String uri = serviceUtil.buildUri(ENDPOINT, pageable, "nazwa", nazwa);
        return serviceUtil.getPage(uri, new ParameterizedTypeReference<RestResponsePage<Projekt>>() {});
    }
}
