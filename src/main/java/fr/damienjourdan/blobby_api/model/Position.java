package fr.damienjourdan.blobby_api.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter 
@Embeddable 
@Builder 
@AllArgsConstructor 
@NoArgsConstructor
public class Position {
    private Integer x;
    private Integer y;
}
