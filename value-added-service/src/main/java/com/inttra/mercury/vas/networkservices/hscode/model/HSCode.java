package com.inttra.mercury.vas.networkservices.hscode.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HSCode {
    private String chapterCode;
    private String chapterCodeDescription;
    private String subChapterCode;
    private String subChapterDescription;
    private String hsCode;
    private String description;
}
