package it.xplants.rs.components;

import java.util.List;

import org.apache.cayenne.query.ObjectSelect;

import com.webobjects.appserver.WOActionResults;
import com.webobjects.appserver.WOContext;

import it.xplants.rs.cayenne.Amministratore;
import it.xplants.rs.cayenne.Automezzo;

public class AmministratoreEditor extends BaseComponent {
	public AmministratoreEditor(WOContext context) {
		super(context);
	}

	public Amministratore selectedRecord;

	public WOActionResults saveChangesAction() {
		application().objectContext().commitChanges();
		return null;
	}

	public Automezzo currentAutomezzo;
	private List<Automezzo> theAutomezzi;

	public List<Automezzo> theAutomezzi() {
		if (theAutomezzi == null) {
			theAutomezzi = ObjectSelect.query(Automezzo.class).where(Automezzo.OBSOLETO.isFalse()).orderBy(Automezzo.THE_AUTOMEZZO.ascInsensitives()).select(application().objectContext());
		}
		return theAutomezzi;
	}
}