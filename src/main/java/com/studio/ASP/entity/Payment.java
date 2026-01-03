package com.studio.ASP.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "asp_mast_payment")
public class Payment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "booking_id", nullable = false)
	private String bookingId;

	@Column(name = "total_amount", nullable = false)
	private String totalAmount;

	@Column(name = "balance_amount", nullable = false)
	private String balanceAmount;

	@Column(name = "advance_amount", nullable = false)
	private String advanceAmount;

	@Lob
	@Column(name = "file", nullable = false, columnDefinition = "LONGBLOB")
	private byte[] file;

	@Column(name = "file_name", nullable = false)
	private String fileName;

}
