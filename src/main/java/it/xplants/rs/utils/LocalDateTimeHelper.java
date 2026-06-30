package it.xplants.rs.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeHelper {

	public LocalDateTimeHelper() {
		// TODO Auto-generated constructor stub
	}

	public static String standardFormat(LocalDateTime j) {
		if (j == null)
			return null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		return j.format(formatter);
	}

	public static String yyyy(LocalDate j) {
		if (j == null)
			return null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy");
		return j.format(formatter);
	}

}
