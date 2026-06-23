package com.project.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.client.RestClient;

import java.util.Optional;

public class ServiceUtil {

    private final RestClient restClient;

    public ServiceUtil(RestClient restClient) {
        this.restClient = restClient;
    }

    public String buildUri(String baseEndpoint, Pageable pageable) {
        StringBuilder uri = new StringBuilder(baseEndpoint);
        uri.append("?page=").append(pageable.getPageNumber())
           .append("&size=").append(pageable.getPageSize());
        if (pageable.getSort().isSorted()) {
            Sort.Order order = pageable.getSort().iterator().next();
            uri.append("&sort=").append(order.getProperty())
               .append(",").append(order.getDirection().name().toLowerCase());
        }
        return uri.toString();
    }

    public String buildUri(String baseEndpoint, Pageable pageable, String paramName, String paramValue) {
        String uri = buildUri(baseEndpoint, pageable);
        if (paramValue != null && !paramValue.isBlank()) {
            uri += "&" + paramName + "=" + paramValue;
        }
        return uri;
    }

    public <T> Page<T> getPage(String uri, ParameterizedTypeReference<RestResponsePage<T>> typeRef) {
        RestResponsePage<T> page = restClient.get()
            .uri(uri)
            .retrieve()
            .body(typeRef);
        return page != null ? page : new RestResponsePage<>();
    }
}
