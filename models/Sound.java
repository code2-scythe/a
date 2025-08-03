package com.example.echotune.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sounds")
public class Sound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sound_id", nullable = false)
    private Integer soundId;

    @NotBlank(message = "The 'Title' field is required.")
    @Size(max = 255, message = "The 'Title' field can have a maximum of 255 characters.")
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @NotBlank(message = "The 'Path' field is required.")
    @Size(max = 255, message = "The 'Path' field can have a maximum of 255 characters.")
    @Column(name = "path", nullable = false, length = 255, unique = true)
    private String path;

}