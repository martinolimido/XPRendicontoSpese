package it.xplants.rs.components;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.Calendar;

import org.apache.cayenne.exp.Expression;

import com.webobjects.appserver.WOActionResults;
import com.webobjects.appserver.WOContext;
import com.webobjects.foundation.NSArray;
import com.webobjects.foundation.NSDictionary;
import com.webobjects.foundation.NSMutableArray;

import er.extensions.appserver.ERXDisplayGroup;
import it.xplants.rs.cayenne.Rendiconto;
import it.xplants.rs.utils.DateTools;

public class Main extends BaseComponent {

	public Main(WOContext context) {
		super(context);
		try {
			qYear = Integer.parseInt(context.request().stringFormValueForKey("year"));
		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	private NSArray<NSDictionary<String, Object>> daysPerMonths;

	public NSDictionary<String, Object> currentDaysPerMonth;

	public NSArray<NSDictionary<String, Object>> daysPerMonths() {
		if (daysPerMonths == null && qYear != null) {
//			String sql = "select MONTH(RendicontoRiga.dataEvento), COUNT(*) from RendicontoRiga inner join Rendiconto on Rendiconto.id = RendicontoRiga.idRendicontoMensile where YEAR(RendicontoRiga.dataEvento) = " + qYear + " and Rendiconto.idAmministratore = " + session().amministratore.primaryKey() + " group by MONTH(RendicontoRiga.dataEvento);";
//			daysPerMonths = EOUtilities.rawRowsForSQL(session().defaultEditingContext(), "XPRS", sql, new NSArray<String>("mese", "giorni"));
		}
		return daysPerMonths;
	}

	public String currentDaysPerMonthMeseLabel() {
		Number mese = (Number) currentDaysPerMonth.objectForKey("mese");
		if (mese != null) {
			return DateTools.monthName(mese.intValue());
		}
		return null;
	}

	public WOActionResults updateTotaleAction() {
		currentRecord.updateTotali();
		return null;
	}

	public Rendiconto currentRecord;
	private NSMutableArray<Integer> theYears;

	public WOActionResults searchAction() {
		if (!hasSession())
			return null;
		daysPerMonths = null;
		Expression qualifier = session().amministratore != null ? Rendiconto.ID_AMMINISTRATORE.eq(session().amministratore.primaryKey()) : Rendiconto.ID_AMMINISTRATORE.isNull();
		if (qYear != null) {
			LocalDate min = LocalDate.of(qYear, Month.JANUARY, 1);
			LocalDate max = LocalDate.of(qYear, Month.DECEMBER, 31);
			qualifier = qualifier.andExp(Rendiconto.DATA_PRESENTAZIONE.gte(min), Rendiconto.DATA_PRESENTAZIONE.lte(max));
		}
		System.out.println("qualifier\n" + qualifier);
		NSArray<Rendiconto> array = Rendiconto.fetchRendicontos(application().objectContext(), qualifier, Rendiconto.DATA_PRESENTAZIONE.ascs());
		getDisplayGroup().setObjectArray(array);
		updateTotals();
		return null;
	}

	private ERXDisplayGroup<Rendiconto> _displayGroup;

	public ERXDisplayGroup<Rendiconto> getDisplayGroup() {
		if (_displayGroup == null) {
			_displayGroup = new ERXDisplayGroup<>();
			_displayGroup.setNumberOfObjectsPerBatch(48);
			_displayGroup.setCurrentBatchIndex(1);
		}
		return _displayGroup;
	}

	public Integer qYear;
	public Integer currentInteger;

	public NSArray<Integer> theYears() {
		if (theYears == null) {
			theYears = new NSMutableArray<>();
			int min = 2016;
			int max = DateTools.get(LocalDate.now(), Calendar.YEAR);
			int current = min;
			while (current <= max) {
				theYears.add(current);
				current++;
			}
		}
		return theYears;
	}

	private BigDecimal theTotaleGiornateForfaitPresentato, theTotaleGiornateForfait;

//    <td><wo:str value="$theTotaleGiornateForfait" formatter="$application.noDecimals" /> </td>
//    <td><wo:str value="$theTotaleRimborsoPresentato" formatter="$application.twoDecimals" /></td>
//    <td><wo:str value="$theTotaleRimborso" formatter="$application.twoDecimals" /></td>
//    <td> <wo:str value="$theDiffRimborso" formatter="$application.twoDecimals" /> </td>
//    <td> <wo:str value="$theTotaleKMPresentato" formatter="$application.noDecimals" /> </td>
//    <td> <wo:str value="$theTotaleKM" formatter="$application.noDecimals" /> </td>

	private void updateTotals() {
		theTotaleGiornateForfait = BigDecimal.ZERO;
		theTotaleGiornateForfaitPresentato = BigDecimal.ZERO;
		theTotaleRimborsoPresentato = BigDecimal.ZERO;
		theTotaleRimborso = BigDecimal.ZERO;
		theDiffRimborso = BigDecimal.ZERO;
		theTotaleKMPresentato = BigDecimal.ZERO;
		theTotaleKM = BigDecimal.ZERO;
		NSArray<Rendiconto> array = getDisplayGroup().allObjects();
		for (Rendiconto r : array) {
			theTotaleGiornateForfait = theTotaleGiornateForfait.add(r.theTotaleGiornateForfait());
			theTotaleGiornateForfaitPresentato = theTotaleGiornateForfaitPresentato.add(r.theTotaleGiornateForfaitPresentato());
			theTotaleRimborsoPresentato = theTotaleRimborsoPresentato.add(r.theTotaleRimborsoPresentato());
			theTotaleRimborso = theTotaleRimborso.add(r.theTotaleRimborso());
			theDiffRimborso = theDiffRimborso.add(r.theDiffRimborso());
			theTotaleKMPresentato = theTotaleKMPresentato.add(r.theTotaleKMPresentato());
			theTotaleKM = theTotaleKM.add(r.theTotaleKM());
		}
	}

	public BigDecimal theTotaleGiornateForfaitPresentato() {
		if (theTotaleGiornateForfaitPresentato == null) {
			updateTotals();
		}
		return theTotaleGiornateForfaitPresentato;
	}

	public BigDecimal theTotaleGiornateForfait() {
		if (theTotaleGiornateForfait == null) {
			updateTotals();
		}
		return theTotaleGiornateForfait;
	}

	public BigDecimal theTotaleRimborsoPresentato() {
		if (theTotaleRimborsoPresentato == null) {
			updateTotals();
		}
		return theTotaleRimborsoPresentato;
	}

	public BigDecimal theTotaleRimborso() {
		if (theTotaleRimborso == null) {
			updateTotals();
		}
		return theTotaleRimborso;
	}

	private BigDecimal theTotaleRimborsoPresentato, theTotaleRimborso, theDiffRimborso, theTotaleKMPresentato, theTotaleKM;

	public BigDecimal theDiffRimborso() {
		if (theDiffRimborso == null) {
			updateTotals();
		}
		return theDiffRimborso;
	}

	public BigDecimal theTotaleKMPresentato() {
		if (theTotaleKMPresentato == null) {
			updateTotals();
		}
		return theTotaleKMPresentato;
	}

	public BigDecimal theTotaleKM() {
		if (theTotaleKM == null) {
			updateTotals();
		}
		return theTotaleKM;
	}
}
