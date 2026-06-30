package it.xplants.rs.components;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalField;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

import org.apache.cayenne.ObjectContext;
import org.apache.cayenne.exp.Expression;
import org.apache.cayenne.query.ObjectSelect;
import org.json.JSONArray;

import com.webobjects.appserver.WOContext;

import er.extensions.components.ERXStatelessComponent;
import it.xplants.rs.Application;
import it.xplants.rs.Session;
import it.xplants.rs.cayenne.Rendiconto;
import it.xplants.rs.cayenne.RendicontoRiga;
import it.xplants.rs.utils.DateTools;

public class Wrapper extends ERXStatelessComponent {
	public Wrapper(WOContext context) {
		super(context);
	}

	public boolean hasAmministratore() {
		return hasSession() && ((Session) session()).amministratore != null;
	}

	private List<LocalDate> theDates;

	public List<LocalDate> theDates() {
		if (theDates == null && hasAmministratore()) {
			Integer qYear = intValueForBinding("year", LocalDate.now().getYear());
			Expression qualifier = RendicontoRiga.THE_RENDICONTO.dot(Rendiconto.ID_AMMINISTRATORE).eq(((Session) session()).amministratore.primaryKey());

			LocalDate min = LocalDate.of(qYear, 1, 1);
			LocalDate max =LocalDate.of(qYear, 12, 31);
			qualifier = qualifier.andExp(RendicontoRiga.THE_RENDICONTO.dot(Rendiconto.DATA_PRESENTAZIONE).gte(min), RendicontoRiga.THE_RENDICONTO.dot(Rendiconto.DATA_PRESENTAZIONE).lte(max));
			ObjectContext context = ((Application) application()).objectContext();
			theDates = ObjectSelect.columnQuery(RendicontoRiga.class, RendicontoRiga.DATA_EVENTO).where(qualifier).distinct().select(context);

		}
		return theDates;
	}

	private Integer theYear;

	public Integer theYear() {
		if (theYear == null) {
			GregorianCalendar gc = (GregorianCalendar) GregorianCalendar.getInstance(Locale.ITALIAN);
			theYear = gc.get(Calendar.YEAR);
		}
		return theYear;
	}

	private JSONArray theJSONDates;

	public JSONArray getTheJSONDates() {
		if (theJSONDates == null && theDates() != null) {
			theJSONDates = new JSONArray();
//			SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd");
			for (LocalDate nsTimestamp : theDates) {
				Date d = java.util.Date.from(nsTimestamp.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
				theJSONDates.put(d.getTime());
			}

		}
		return theJSONDates;
	}

	@Override
	public void reset() {
		theJSONDates = null;
		theDates = null;
		super.reset();
	}
}