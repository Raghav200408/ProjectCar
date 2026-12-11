package com.Project.ProjectC.model;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class QualityReviewRequestDTO {
    @NotBlank @Pattern(regexp = "approve|rework") private String decision;
    @NotNull @PositiveOrZero private Long version;
    @Size(max = 2000) private String reason;
}
