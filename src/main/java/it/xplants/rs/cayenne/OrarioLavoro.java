package it.xplants.rs.cayenne;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

import org.apache.cayenne.ObjectContext;
import org.apache.cayenne.exp.Expression;
import org.apache.cayenne.query.ObjectSelect;
import org.apache.cayenne.query.Ordering;

import com.webobjects.foundation.NSArray;

import it.xplants.rs.cayenne.auto._OrarioLavoro;

public class OrarioLavoro extends _OrarioLavoro {

	private static final long serialVersionUID = 1L;

	public static NSArray<OrarioLavoro> fetchOrarioLavoros(ObjectContext ec, Expression q, List<Ordering> s) {
		return new NSArray<OrarioLavoro>(ObjectSelect.query(OrarioLavoro.class).where(q).orderBy(s).select(ec));
	}

	public Integer primaryKey() {
		return (getObjectId() != null && !getObjectId().isTemporary()) ? (Integer) getObjectId().getIdSnapshot().get(ID_PK_COLUMN) : null;
	}

	public static OrarioLavoro createOrarioLavoro(ObjectContext editingContext, String theLavoratore, int month, int year) {
		GregorianCalendar gc = (GregorianCalendar) GregorianCalendar.getInstance(Locale.ITALIAN);

		gc.set(GregorianCalendar.YEAR, year);
		gc.set(GregorianCalendar.MONTH, month);
		gc.set(GregorianCalendar.HOUR_OF_DAY, 12);
		gc.set(GregorianCalendar.MINUTE, 0);
		gc.set(GregorianCalendar.SECOND, 0);
		int max = gc.getActualMaximum(GregorianCalendar.DAY_OF_MONTH);
		gc.set(GregorianCalendar.DAY_OF_MONTH, max);
		gc.add(GregorianCalendar.SECOND, 0);

		LocalDate dataA = gc.toZonedDateTime().toLocalDate();
		gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
		gc.add(GregorianCalendar.SECOND, 0);
		LocalDate dataDa = gc.toZonedDateTime().toLocalDate();

		OrarioLavoro eo = editingContext.newObject(OrarioLavoro.class);
		eo.setDataA(dataA);
		eo.setDataDa(dataDa);
		eo.setTheLavoratore(theLavoratore);
		for (int i = 1; i <= max; i++) {
			gc.set(GregorianCalendar.DAY_OF_MONTH, i);
			gc.add(GregorianCalendar.SECOND, 0);
			LocalDate dataGiorno = gc.toZonedDateTime().toLocalDate();
			GiornataLavorativa gl = editingContext.newObject(GiornataLavorativa.class);
			// createGiornataLavorativa(editingContext, dataGiorno, BigDecimal.ZERO,
			// BigDecimal.ZERO, BigDecimal.ZERO, eo)
			gl.setDataGiorno(dataGiorno);
			gl.setTheOreFerie(BigDecimal.ZERO);
			gl.setTheOreLavorate(BigDecimal.ZERO);
			gl.setTheOrePermessi(BigDecimal.ZERO);
			int dow = gc.get(GregorianCalendar.DAY_OF_WEEK);
			if (!(GregorianCalendar.SUNDAY == dow) && !(GregorianCalendar.SATURDAY == dow)) {
				gl.setTheOreLavorate(new BigDecimal(8));
			}
			gl.setTheOrarioLavoro(eo);

		}
		return eo;
	}

}
