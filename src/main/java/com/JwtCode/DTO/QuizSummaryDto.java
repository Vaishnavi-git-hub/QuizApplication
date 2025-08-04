package com.JwtCode.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class QuizSummaryDto {

    private Long id;
    private String name;
    private int durationInMinutes;
}
