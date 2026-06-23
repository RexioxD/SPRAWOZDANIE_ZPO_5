package com.project.service;

import com.project.model.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);

    private static final String ENDPOINT = "/api/studenci";

    private final RestClient restClient;
    private final ServiceUtil serviceUtil;

    public StudentServiceImpl(RestClient restClient) {
        this.restClient = restClient;
        this.serviceUtil = new ServiceUtil(restClient);
    }

    @Override
    public Optional<Student> getStudent(Integer studentId) {
        logger.debug("Pobieranie studenta o id: {}", studentId);
        try {
            Student student = restClient.get()
                .uri(ENDPOINT + "/{id}", studentId)
                .retrieve()
                .body(Student.class);
            return Optional.ofNullable(student);
        } catch (Exception e) {
            logger.warn("Nie znaleziono studenta o id: {}", studentId);
            return Optional.empty();
        }
    }

    @Override
    public Student setStudent(Student student) {
        if (student.getStudentId() == null) {
            logger.info("Tworzenie nowego studenta: {} {}", student.getImie(), student.getNazwisko());
            return restClient.post()
                .uri(ENDPOINT)
                .body(student)
                .retrieve()
                .body(Student.class);
        } else {
            logger.info("Aktualizacja studenta o id: {}", student.getStudentId());
            return restClient.put()
                .uri(ENDPOINT + "/{id}", student.getStudentId())
                .body(student)
                .retrieve()
                .body(Student.class);
        }
    }

    @Override
    public void deleteStudent(Integer studentId) {
        logger.info("Usuwanie studenta o id: {}", studentId);
        restClient.delete()
            .uri(ENDPOINT + "/{id}", studentId)
            .retrieve()
            .toBodilessEntity();
    }

    @Override
    public Page<Student> getStudenci(Pageable pageable) {
        logger.debug("Pobieranie studentów, strona: {}", pageable.getPageNumber());
        String uri = serviceUtil.buildUri(ENDPOINT, pageable);
        return serviceUtil.getPage(uri, new ParameterizedTypeReference<RestResponsePage<Student>>() {});
    }

    @Override
    public Optional<Student> getStudentByNrIndeksu(String nrIndeksu) {
        logger.debug("Wyszukiwanie studenta po nr indeksu: {}", nrIndeksu);
        try {
            Student student = restClient.get()
                .uri(ENDPOINT + "?nrIndeksu={nrIndeksu}", nrIndeksu)
                .retrieve()
                .body(Student.class);
            return Optional.ofNullable(student);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Student> getStudenciByNazwisko(String nazwisko) {
        logger.debug("Wyszukiwanie studentów po nazwisku: {}", nazwisko);
        try {
            Student[] students = restClient.get()
                .uri(ENDPOINT + "?nazwisko={nazwisko}", nazwisko)
                .retrieve()
                .body(Student[].class);
            return students != null ? Arrays.asList(students) : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
