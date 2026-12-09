package fr.damienjourdan.blobby_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data 
@AllArgsConstructor 
@Builder 
public class MoveInputDto {
    @NotNull @PositiveOrZero
    public Integer x;

    @NotNull @PositiveOrZero
    public Integer y;
}
