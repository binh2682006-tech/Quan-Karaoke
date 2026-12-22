package com.anh10.karaoke.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class PhanQuyenId implements Serializable {

    @Column(name = "MaNhom")
    private Integer maNhom;

    @Column(name = "MaCN", length = 10)
    private String maCN;
}
