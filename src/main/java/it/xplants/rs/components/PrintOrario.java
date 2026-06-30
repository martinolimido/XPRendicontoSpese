package it.xplants.rs.components;

import java.util.List;

import org.apache.cayenne.query.ObjectSelect;

import com.webobjects.appserver.WOContext;

import er.extensions.components.ERXComponent;
import it.xplants.rs.cayenne.GiornataLavorativa;
import it.xplants.rs.cayenne.OrarioLavoro;

public class PrintOrario extends ERXComponent {
	public PrintOrario(WOContext context) {
		super(context);
	}

	public OrarioLavoro selectedRecord;
	public GiornataLavorativa currentGiornata;

	public List<GiornataLavorativa> theGiornateLavorative() {
		return ObjectSelect.query(GiornataLavorativa.class).where(GiornataLavorativa.THE_ORARIO_LAVORO.eq(selectedRecord)).orderBy(GiornataLavorativa.DATA_GIORNO.ascs()).select(selectedRecord.getObjectContext());

	}
}