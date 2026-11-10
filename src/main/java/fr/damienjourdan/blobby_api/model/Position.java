package fr.damienjourdan.blobby_api.model;

import jakarta.persistence.Embeddable;

@Embeddable 
public class Position {
    private Integer x;
    private Integer y;
}
