package it.xplants.rs.components;

import java.util.List;

import org.apache.cayenne.query.ObjectSelect;

import com.webobjects.appserver.WOActionResults;
import com.webobjects.appserver.WOContext;

import er.extensions.components.ERXComponent;
import it.xplants.rs.cayenne.GiornataLavorativa;
import it.xplants.rs.cayenne.OrarioLavoro;
import it.xplants.rs.utils.LocalDateHelper;

public class OrarioLavoroEditor extends ERXComponent {
	public OrarioLavoroEditor(WOContext context) {
		super(context);
	}

	public OrarioLavoro selectedRecord;
	public GiornataLavorativa currentGiornata;

	public WOActionResults saveChangesAction() {
		selectedRecord.getObjectContext().commitChanges();
		return null;
	}

	public String currentGiornataData() {
		return LocalDateHelper.standardFormatWithDay(currentGiornata.getDataGiorno());
	}

	public List<GiornataLavorativa> theGiornateLavorative() {
		return ObjectSelect.query(GiornataLavorativa.class).where(GiornataLavorativa.THE_ORARIO_LAVORO.eq(selectedRecord)).orderBy(GiornataLavorativa.DATA_GIORNO.ascs()).select(selectedRecord.getObjectContext());

	}

}