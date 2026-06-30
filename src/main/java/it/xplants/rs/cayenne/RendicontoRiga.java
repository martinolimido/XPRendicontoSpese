package it.xplants.rs.cayenne;

import java.math.BigDecimal;

import it.xplants.rs.Application;
import it.xplants.rs.cayenne.auto._RendicontoRiga;

public class RendicontoRiga extends _RendicontoRiga {

	private static final long serialVersionUID = 1L;

	public Integer primaryKey() {
		return (getObjectId() != null && !getObjectId().isTemporary()) ? (Integer) getObjectId().getIdSnapshot().get(ID_PK_COLUMN) : null;
	}

//	public BigDecimal theTotaleRimborso() {
//		BigDecimal theTotaleRimborso = getTheKM().multiply(getTheRendiconto().getTheAutomezzo().getTheCostoKM()).add(getTheAltriTrasporti()).add(getTheHotel()).add(getThePasti()).add(getThePedaggi());
//		if (isFlagRimborsoFortettario()) {
//			theTotaleRimborso = ((Application) Application.application()).theImportoForfait.add(theTotaleRimborso);
//		}
//		return theTotaleRimborso;
//	}

	public BigDecimal theTotaleRimborso() {
		BigDecimal theTotaleRimborso = getTheKM().multiply(getTheRendiconto().getTheAutomezzo().getTheCostoKM()).add(getTheAltriTrasporti()).add(getTheHotel()).add(getThePasti()).add(getThePedaggi());
		if (isFlagRimborsoFortettario() && getTheImportoForfait() != null) {
			theTotaleRimborso = getTheImportoForfait().add(theTotaleRimborso);
		}
		return theTotaleRimborso;
	}
}
