package it.xplants.rs.components;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

import org.apache.cayenne.exp.Expression;

import com.webobjects.appserver.WOActionResults;
import com.webobjects.appserver.WOContext;
import com.webobjects.foundation.NSArray;
import com.webobjects.foundation.NSMutableArray;

import er.extensions.appserver.ERXDisplayGroup;
import it.xplants.rs.cayenne.OrarioLavoro;
import it.xplants.rs.utils.DateTools;

public class OrariLavoroList extends BaseComponent {
	public OrariLavoroList(WOContext context) {
		super(context);
	}

	private ERXDisplayGroup<OrarioLavoro> displayGroup;
	public OrarioLavoro currentRecord;
	private NSMutableArray<Integer> theYears;
	public String qLavoratore;

	public WOActionResults searchAction() {
		Expression qualifier = null;
		if (qYear != null) {
			GregorianCalendar gc = (GregorianCalendar) GregorianCalendar.getInstance(Locale.ITALIAN);
			gc.set(Calendar.YEAR, qYear);
			gc.set(Calendar.DAY_OF_YEAR, 1);
			LocalDate min = DateTools.actualMin(gc.toZonedDateTime().toLocalDate(), Calendar.DAY_OF_YEAR);
			LocalDate max = DateTools.actualMax(min, Calendar.DAY_OF_YEAR);
			qualifier = qualifier != null ? qualifier.andExp(OrarioLavoro.DATA_DA.gte(min), OrarioLavoro.DATA_A.lte(max)) : OrarioLavoro.DATA_DA.gte(min).andExp(OrarioLavoro.DATA_A.lte(max));
		}
		displayGroup.setObjectArray(OrarioLavoro.fetchOrarioLavoros(application().objectContext(), qualifier, OrarioLavoro.DATA_DA.descs()));

		displayGroup.setCurrentBatchIndex(1);
		return null;
	}

	public ERXDisplayGroup<OrarioLavoro> displayGroup() {
		if (displayGroup == null) {
			displayGroup = new ERXDisplayGroup<>();
			displayGroup.setNumberOfObjectsPerBatch(12);
			displayGroup.setCurrentBatchIndex(1);
		}
		return displayGroup;
	}

	public Integer qYear;
	public Integer currentInteger;

	public NSArray<Integer> theYears() {
		if (theYears == null) {
			theYears = new NSMutableArray<>();
			int min = 2019;
			int max = DateTools.get(LocalDate.now(), Calendar.YEAR);
			int current = min;
			while (current <= max) {
				theYears.add(current);
				current++;
			}
		}
		return theYears;
	}
}