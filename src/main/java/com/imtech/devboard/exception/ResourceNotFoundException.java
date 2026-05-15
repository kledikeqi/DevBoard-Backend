package com.imtech.devboard.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String resource) {
        super(resource + " not found");
    }

    public ResourceNotFoundException(String resource, String id) {
        super(resource + " with id '" + id + "' not found");
    }
}