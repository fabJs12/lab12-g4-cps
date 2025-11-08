package com.tecsup.petclinic.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 
 * @author jgomezm
 *
 */
@NoArgsConstructor
@Entity(name = "visits")
@Data
public class Visit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

    @Column(name = "pet_id")
    private Integer petId;

    @Column(name = "vet_id")
    private Integer vetId;

	@Column(name = "visit_date")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date visitDate;

	@Column(name = "description")
	private String description;

	@Column(name = "cost")
    private Double cost;
}