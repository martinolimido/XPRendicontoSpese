package it.xplants.rs.components;

import java.util.List;

import org.apache.cayenne.exp.Expression;
import org.apache.cayenne.query.ObjectSelect;

import com.webobjects.appserver.WOContext;

import it.xplants.rs.cayenne.RendicontoRiga;

public class RendicontoPrint extends RendicontoEditor {
	private List<RendicontoRiga> theRighe;

	public RendicontoPrint(WOContext context) {
		super(context);
	}

	public String getCss() {
		if ("loxo".equalsIgnoreCase(selectedRecord.getAzienda()))
			return "css/print/PrintRendiconto-loxo.css";
		return "css/print/PrintRendiconto.css";
	}

	/**
	 * @return the theRighe
	 */
	public List<RendicontoRiga> theRighe() {
		if (theRighe == null) {
			Expression qualifier = RendicontoRiga.THE_RENDICONTO.eq(selectedRecord).andExp(RendicontoRiga.FLAG_INCLUSO_NEL_RENDICONTO.isTrue());
			theRighe = ObjectSelect.query(RendicontoRiga.class).where(qualifier).orderBy(RendicontoRiga.DATA_EVENTO.ascs()).select(application().objectContext());
		}
		return theRighe;
	}
}