package it.xplants.rs.cayenne;

import it.xplants.rs.cayenne.auto._Destinazione;

public class Destinazione extends _Destinazione {

	private static final long serialVersionUID = 1L;

	public Integer primaryKey() {
		return (getObjectId() != null && !getObjectId().isTemporary()) ? (Integer) getObjectId().getIdSnapshot().get(ID_PK_COLUMN) : null;
	}
}
