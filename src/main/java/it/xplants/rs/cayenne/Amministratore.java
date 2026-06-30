package it.xplants.rs.cayenne;

import java.math.BigDecimal;
import java.math.RoundingMode;

import it.xplants.rs.Application;
import it.xplants.rs.cayenne.auto._Amministratore;

public class Amministratore extends _Amministratore {

	private static final long serialVersionUID = 1L;

	public Integer primaryKey() {
		return (getObjectId() != null && !getObjectId().isTemporary()) ? (Integer) getObjectId().getIdSnapshot().get(ID_PK_COLUMN) : null;
	}

	public BigDecimal getTheRimborsiKMAnnoTeorici() {
		return getTheKMAnnoTeorici().multiply(getTheAutomezzo().getTheCostoKM());
	}

	public BigDecimal getTheKMMeseTeorici() {
		return getTheKMAnnoTeorici().divide(new BigDecimal(12), 4, RoundingMode.HALF_EVEN);
	}

	public BigDecimal getTheRimborsiForfaitAnnoTeorici() {
		BigDecimal ifbg = getRimborsoForfaittario() != null ? getRimborsoForfaittario() : ((Application) Application.application())._theImportoForfait;
		return getTheViaggiAnnoTeorici().multiply(ifbg);
	}

	public BigDecimal getTheRimborsiAnnoTeorici() {
		return getTheRimborsiKMAnnoTeorici().add(getTheRimborsiForfaitAnnoTeorici());
	}

	public BigDecimal getTheRimborsiKMMensiliTeorici() {
		return getTheRimborsiKMAnnoTeorici().divide(new BigDecimal(12), 4, RoundingMode.HALF_EVEN);
	}

	public BigDecimal theRimborsiChilometraggioMensileTeorici() {
		return getTheRimborsiKMMensiliTeorici().divide(getTheAutomezzo().getTheCostoKM(), 4, RoundingMode.HALF_EVEN);
	}

	public BigDecimal getTheRimborsiForfaitMensiliTeorici() {
		return getTheRimborsiForfaitAnnoTeorici().divide(new BigDecimal(12), 4, RoundingMode.HALF_EVEN);
	}

	public BigDecimal getTheRimborsiMensiliTeorici() {
		return getTheRimborsiAnnoTeorici().divide(new BigDecimal(12), 4, RoundingMode.HALF_EVEN);
	}

	public BigDecimal getTheGiornateMensiliTeorici() {
		return getTheViaggiAnnoTeorici().divide(new BigDecimal(12), 4, RoundingMode.HALF_EVEN);
	}
}
