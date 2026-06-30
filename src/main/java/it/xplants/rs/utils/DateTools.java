package it.xplants.rs.utils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

public class DateTools {

	public DateTools() {
		// TODO Auto-generated constructor stub
	}

	public static LocalDate currentYearMin() {
		GregorianCalendar gc = (GregorianCalendar) Calendar.getInstance(Locale.ITALY);
		gc.set(Calendar.DAY_OF_YEAR, 1);
		gc.set(Calendar.HOUR_OF_DAY, 12);
		gc.set(Calendar.MINUTE, 0);
		gc.set(Calendar.SECOND, 0);
		return gc.toZonedDateTime().toLocalDate();
	}

	public static LocalDate currentYearMax() {
		GregorianCalendar gc = (GregorianCalendar) Calendar.getInstance(Locale.ITALY);
		gc.set(Calendar.DAY_OF_YEAR, gc.getActualMaximum(Calendar.DAY_OF_YEAR));
		gc.set(Calendar.HOUR_OF_DAY, 12);
		gc.set(Calendar.MINUTE, 0);
		gc.set(Calendar.SECOND, 0);
		return gc.toZonedDateTime().toLocalDate();
	}

	public static LocalDate add(LocalDate d, int field, int amount) {
		GregorianCalendar gc = GregorianCalendar.from(d.atStartOfDay(ZoneId.systemDefault()));
		gc.set(Calendar.HOUR_OF_DAY, 12);
		gc.set(Calendar.MINUTE, 0);
		gc.set(Calendar.SECOND, 0);
		gc.add(field, amount);
		return gc.toZonedDateTime().toLocalDate();
	}

	public static int get(LocalDate d, int field) {
		GregorianCalendar gc = GregorianCalendar.from(d.atStartOfDay(ZoneId.systemDefault()));
		gc.set(Calendar.HOUR_OF_DAY, 12);
		gc.set(Calendar.MINUTE, 0);
		gc.set(Calendar.SECOND, 0);
		return gc.get(field);
	}

	public static LocalDate actualMin(LocalDate d, int field) {
		GregorianCalendar gc = GregorianCalendar.from(d.atStartOfDay(ZoneId.systemDefault()));
		gc.set(Calendar.HOUR_OF_DAY, 12);
		gc.set(Calendar.MINUTE, 0);
		gc.set(Calendar.SECOND, 0);
		int a = gc.getActualMinimum(field);
		gc.set(field, a);
		return gc.toZonedDateTime().toLocalDate();
	}

	public static LocalDate actualMax(LocalDate d, int field) {
		GregorianCalendar gc = GregorianCalendar.from(d.atStartOfDay(ZoneId.systemDefault()));
		gc.set(Calendar.HOUR_OF_DAY, 12);
		gc.set(Calendar.MINUTE, 0);
		gc.set(Calendar.SECOND, 0);
		int a = gc.getActualMaximum(field);
		gc.set(field, a);
		return gc.toZonedDateTime().toLocalDate();
	}

	public static LocalDate noon(LocalDate d) {
		GregorianCalendar gc = GregorianCalendar.from(d.atStartOfDay(ZoneId.systemDefault()));
		gc.set(Calendar.HOUR_OF_DAY, 12);
		gc.set(Calendar.MINUTE, 0);
		gc.set(Calendar.SECOND, 0);
		return gc.toZonedDateTime().toLocalDate();
	}

	public static String monthName(int month) {

		switch (month) {
		case 1:
			return "Gennaio";
		case 2:
			return "Febbraio";
		case 3:
			return "Marzo";
		case 4:
			return "Aprile";
		case 5:
			return "Maggio";
		case 6:
			return "Giugno";
		case 7:
			return "Luglio";
		case 8:
			return "Agosto";
		case 9:
			return "Settembre";
		case 10:
			return "Ottobre";
		case 11:
			return "Novembre";
		case 12:
			return "Dicembre";

		default:
			return "n.d.";
		}

	}

}
