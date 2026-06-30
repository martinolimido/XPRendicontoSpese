package it.xplants.rs.cayenne;

import java.math.BigDecimal;
import java.util.List;

import org.apache.cayenne.ObjectContext;
import org.apache.cayenne.exp.Expression;
import org.apache.cayenne.query.ObjectSelect;
import org.apache.cayenne.query.Ordering;

import com.webobjects.foundation.NSArray;

import it.xplants.rs.cayenne.auto._Rendiconto;

public class Rendiconto extends _Rendiconto {

	public static NSArray<Rendiconto> fetchRendicontos(ObjectContext ec, Expression q, List<Ordering> s) {
		return new NSArray<Rendiconto>(ObjectSelect.query(Rendiconto.class).where(q).orderBy(s).select(ec));
	}

	public Integer primaryKey() {
		return (getObjectId() != null && !getObjectId().isTemporary()) ? (Integer) getObjectId().getIdSnapshot().get(ID_PK_COLUMN) : null;
	}

	private static final long serialVersionUID = 1L;

	private BigDecimal theTotaleKM;
	private BigDecimal theTotaleKMPresentato;
	private BigDecimal theTotaleRimborso;
	private BigDecimal theTotaleRimborsoPresentato;
	private BigDecimal theTotaleGiornateForfait;
	private BigDecimal theTotaleGiornateForfaitPresentato;
	private BigDecimal theTotaleImportoGiornateForfait;
	private BigDecimal theTotaleImportoGiornateForfaitPresentato;

	public void updateTotali() {
		theTotaleKM = BigDecimal.ZERO;
		theTotaleKMPresentato = BigDecimal.ZERO;
		theTotaleRimborso = BigDecimal.ZERO;
		theTotaleRimborsoPresentato = BigDecimal.ZERO;
		theTotaleGiornateForfait = BigDecimal.ZERO;
		theTotaleGiornateForfaitPresentato = BigDecimal.ZERO;
		theTotaleImportoGiornateForfait = BigDecimal.ZERO;
		theTotaleImportoGiornateForfaitPresentato = BigDecimal.ZERO;
		List<RendicontoRiga> righe = getTheRighe();
		for (RendicontoRiga r : righe) {
			theTotaleKM = theTotaleKM.add(r.getTheKM());
			theTotaleRimborso = theTotaleRimborso.add(r.theTotaleRimborso());
			if (r.isFlagRimborsoFortettario()) {
				theTotaleGiornateForfait = theTotaleGiornateForfait.add(BigDecimal.ONE);
				theTotaleImportoGiornateForfait = theTotaleImportoGiornateForfait.add(r.getTheImportoForfait());
			}
			if (r.isFlagInclusoNelRendiconto()) {
				theTotaleKMPresentato = theTotaleKMPresentato.add(r.getTheKM());
				theTotaleRimborsoPresentato = theTotaleRimborsoPresentato.add(r.theTotaleRimborso());
				if (r.isFlagRimborsoFortettario()) {
					theTotaleGiornateForfaitPresentato = theTotaleGiornateForfaitPresentato.add(BigDecimal.ONE);
					theTotaleImportoGiornateForfaitPresentato = theTotaleImportoGiornateForfaitPresentato.add(r.getTheImportoForfait());
				}

			}
		}
	}

	public BigDecimal getTheTotaleImportoGiornateForfait() {
		if (theTotaleImportoGiornateForfait == null) {
			updateTotali();
		}
		return theTotaleImportoGiornateForfait;
	}

	public BigDecimal getTheTotaleImportoGiornateForfaitPresentato() {
		if (theTotaleImportoGiornateForfaitPresentato == null) {
			updateTotali();
		}
		return theTotaleImportoGiornateForfaitPresentato;
	}

	public String theAmministratoreInitials() {
		return getTheAmministratore().getTheCognome().substring(0, 1) + getTheAmministratore().getTheNome().substring(0, 1);
	}

	public BigDecimal theTotaleKM() {
		if (theTotaleKM == null) {
			updateTotali();
		}
		return theTotaleKM;
	}

	public BigDecimal theTotaleKMPresentato() {
		if (theTotaleKMPresentato == null) {
			updateTotali();
		}
		return theTotaleKMPresentato;
	}

	public BigDecimal theTotaleRimborso() {
		if (theTotaleRimborso == null) {
			updateTotali();
		}
		return theTotaleRimborso;
	}

	public BigDecimal theTotaleRimborsoPresentato() {
		if (theTotaleRimborsoPresentato == null) {
			updateTotali();
		}
		return theTotaleRimborsoPresentato;
	}

	public BigDecimal theDiffRimborso() {
		return theTotaleRimborso().subtract(theTotaleRimborsoPresentato());
	}

	public BigDecimal theTotaleGiornateForfait() {
		if (theTotaleGiornateForfait == null) {
			updateTotali();
		}
		return theTotaleGiornateForfait;
	}

	public BigDecimal theTotaleGiornateForfaitPresentato() {
		if (theTotaleGiornateForfaitPresentato == null) {
			updateTotali();
		}
		return theTotaleGiornateForfaitPresentato;
	}

}
