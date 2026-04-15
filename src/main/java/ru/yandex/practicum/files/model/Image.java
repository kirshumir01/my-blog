package ru.yandex.practicum.files.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("IMAGES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Image {

    @Id
    private Long id;

    @Column("POST_ID")
    private Long postId;

    @Column("IMAGE")
    private byte[] image;
}