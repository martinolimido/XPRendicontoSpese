package it.xplants.rs.cayenne;

import it.xplants.rs.cayenne.auto._GiornataLavorativa;

public class GiornataLavorativa extends _GiornataLavorativa {

	private static final long serialVersionUID = 1L;

	public Integer primaryKey() {
		return (getObjectId() != null && !getObjectId().isTemporary()) ? (Integer) getObjectId().getIdSnapshot().get(ID_PK_COLUMN) : null;
	}
}
