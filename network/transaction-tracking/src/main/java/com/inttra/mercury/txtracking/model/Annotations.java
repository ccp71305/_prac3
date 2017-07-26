package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public final class Annotations {

    @JsonProperty("Annotations")
    @Getter
    private List<Annotation> annotations = new ArrayList<Annotation>();

    public void addAnnotations(Annotation annotation) {
        annotations.add(annotation);
    }

    public void addAnnotations(String type, String code, String value) {
        annotations.add(new Annotation(type, code, value));
    }
}


