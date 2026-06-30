package it.xplants.rs.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LocalDateHelper {

	public LocalDateHelper() {
		// TODO Auto-generated constructor stub
	}

	public static String standardFormat(LocalDate j) {
		if (j == null)
			return null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		return j.format(formatter);
	}public static String standardFormatWithDay(LocalDate j) {
		if (j == null)
			return null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("E dd/MM/yyyy");
		return j.format(formatter);
	}

	public static String yyyy(LocalDate j) {
		if (j == null)
			return null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy");
		return j.format(formatter);
	}

	public static Integer intYyyy(LocalDate j) {
		if (j == null)
			return null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy");
		return Integer.parseInt(j.format(formatter));
	}

	public static String formatted(LocalDate j, String pattern) {
		if (j == null)
			return null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
		return j.format(formatter);
	}

	public static LocalDate parse(String toParse) {
		if (toParse == null)
			return null;
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			return LocalDate.parse(toParse, formatter);
		} catch (DateTimeParseException e) {
		}
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/MM/yyyy");
			return LocalDate.parse(toParse, formatter);
		} catch (DateTimeParseException e) {
		}
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/M/yyyy");
			return LocalDate.parse(toParse, formatter);
		} catch (DateTimeParseException e) {
		}
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");
			return LocalDate.parse(toParse, formatter);
		} catch (DateTimeParseException e) {
		}
		return null;
	}

}
