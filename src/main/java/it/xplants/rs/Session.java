package it.xplants.rs;

import er.extensions.appserver.ERXSession;
import it.xplants.rs.cayenne.Amministratore;
import it.xplants.rs.cayenne.Rendiconto;

public class Session extends ERXSession {
	private static final long serialVersionUID = 1L;

	public Session() {
	}

	@Override
	public Application application() {
		return (Application) super.application();
	}

	public Amministratore amministratore;
	
	public Rendiconto currentRendiconto;

}
