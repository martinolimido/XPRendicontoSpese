package it.xplants.rs;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.List;

import org.apache.cayenne.ObjectContext;
import org.apache.cayenne.exp.Expression;
import org.apache.cayenne.exp.ExpressionFactory;
import org.apache.cayenne.query.ObjectSelect;

import com.webobjects.appserver.WOActionResults;
import com.webobjects.appserver.WOApplication;
import com.webobjects.appserver.WORequest;

import er.extensions.appserver.ERXDirectAction;
import it.xplants.rs.cayenne.Amministratore;
import it.xplants.rs.cayenne.Automezzo;
import it.xplants.rs.cayenne.OrarioLavoro;
import it.xplants.rs.cayenne.Rendiconto;
import it.xplants.rs.components.AmministratoreEditor;
import it.xplants.rs.components.LetteraIntegrazioneRimborsi;
import it.xplants.rs.components.Main;
import it.xplants.rs.components.OrariLavoroList;
import it.xplants.rs.components.OrarioLavoroEditor;
import it.xplants.rs.components.PrintOrario;
import it.xplants.rs.components.RendicontoEditor;
import it.xplants.rs.components.RendicontoPrint;
import it.xplants.rs.utils.DateTools;
import it.xplants.rs.utils.LocalDateHelper;
import it.xplants.rs.utils.PrincePDFUtils;

public class Nav extends ERXDirectAction {

	public Nav(WORequest r) {
		super(r);
	}

	public Application application() {
		return (Application) WOApplication.application();
	}

	@Override
	public WOActionResults defaultAction() {
		Main page = pageWithName(Main.class);
		page.searchAction();
		return page;
	}

	@Override
	public Session session() {
		return (Session) super.session();
	}

	public WOActionResults addOrarioLavorativoAction() {
		ObjectContext ec = application().objectContext();
		LocalDate now = LocalDate.now();
		now = now.minusMonths(1);
		List<LocalDate> dates = ObjectSelect.columnQuery(OrarioLavoro.class, OrarioLavoro.DATA_A).where(OrarioLavoro.THE_LAVORATORE.eq("Mattia Sbardellati")).orderBy(OrarioLavoro.DATA_A.descs()).distinct().select(ec);

		if (dates.size() > 0) {
			now = dates.get(0);
			now = DateTools.add(now, Calendar.MONTH, 1);
		}
		int month = DateTools.get(now, Calendar.MONTH);
		int year = DateTools.get(now, Calendar.YEAR);
		OrarioLavoro record = OrarioLavoro.createOrarioLavoro(ec, "Mattia Sbardellati", month, year);
		ec.commitChanges();
		OrarioLavoroEditor page = pageWithName(OrarioLavoroEditor.class);
		page.selectedRecord = record;
		return page;
	}

	public WOActionResults editOrarioLavorativoAction() {
		ObjectContext ec = application().objectContext();
		Expression expression = ExpressionFactory.inDbExp(OrarioLavoro.ID_PK_COLUMN, Integer.parseInt(request().stringFormValueForKey("pk")));
		OrarioLavoro record = ObjectSelect.query(OrarioLavoro.class, expression).selectFirst(ec);
		OrarioLavoroEditor page = pageWithName(OrarioLavoroEditor.class);
		page.selectedRecord = record;
		return page;
	}

	public WOActionResults orariLavoroAction() {
		return pageWithName(OrariLavoroList.class);
	}

	public WOActionResults addRendicontoAction() {
		ObjectContext ec = application().objectContext();
		Amministratore theAmministratore = session().amministratore;
		Automezzo theAutomezzo = theAmministratore.getTheAutomezzo();
		LocalDate now = LocalDate.now();
		int day = DateTools.get(now, Calendar.DAY_OF_MONTH);
		LocalDate dataFine = null;
		LocalDate dataInizio = null;
		if (day < 15) {
			dataInizio = DateTools.add(now, Calendar.MONTH, -1);
		} else {
			dataInizio = LocalDate.now();
		}
		dataInizio = DateTools.actualMin(dataInizio, Calendar.DAY_OF_MONTH);
		dataFine = DateTools.actualMax(dataInizio, Calendar.DAY_OF_MONTH);

		Rendiconto r = ec.newObject(Rendiconto.class);
		r.setDataCreazione(LocalDateTime.now());
		r.setDataFine(dataFine);
		r.setDataInizio(dataInizio);
		r.setFlagMostraColonneExtra(false);
		r.setTheAmministratore(theAmministratore);
		r.setTheAutomezzo(theAutomezzo);
		r.setDataPresentazione(dataFine);
		RendicontoEditor page = pageWithName(RendicontoEditor.class);
		page.selectedRecord = r;
		return page;
	}

	public WOActionResults editRendicontoAction() {
		ObjectContext ec = application().objectContext();
		Expression expression = ExpressionFactory.inDbExp(Rendiconto.ID_PK_COLUMN, Integer.parseInt(request().stringFormValueForKey("pk")));
		Rendiconto r = ObjectSelect.query(Rendiconto.class, expression).selectFirst(ec);
		RendicontoEditor page = pageWithName(RendicontoEditor.class);
		page.selectedRecord = r;
		return page;
	}

	public WOActionResults printLetteraAction() throws IOException, InterruptedException {
		ObjectContext ec = application().objectContext();
		Expression expression = ExpressionFactory.inDbExp(Rendiconto.ID_PK_COLUMN, Integer.parseInt(request().stringFormValueForKey("pk")));
		Rendiconto r = ObjectSelect.query(Rendiconto.class, expression).selectFirst(ec);
		LetteraIntegrazioneRimborsi page = pageWithName(LetteraIntegrazioneRimborsi.class);
		page.selectedRecord = r;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
		String filename = formatter.format(r.getDataPresentazione()) + " - " + r.getTheAmministratore().getTheNome() + " " + r.getTheAmministratore().getTheCognome() + "-LetteraIntegrazione.pdf";
		return PrincePDFUtils.viewPDF(page, filename);
	}

	public WOActionResults printRendicontoAction() throws IOException, InterruptedException {
		ObjectContext ec = application().objectContext();
		Expression expression = ExpressionFactory.inDbExp(Rendiconto.ID_PK_COLUMN, Integer.parseInt(request().stringFormValueForKey("pk")));
		Rendiconto r = ObjectSelect.query(Rendiconto.class, expression).selectFirst(ec);
		RendicontoPrint page = pageWithName(RendicontoPrint.class);
		page.selectedRecord = r;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
		String filename = formatter.format(r.getDataPresentazione()) + " - " +
				r.getTheAmministratore().getTheNome() + " " +
				r.getTheAmministratore().getTheCognome() +
				(r.getTheNumero() != null ? " - " + r.getTheNumero() : "") +
				".pdf";
		return PrincePDFUtils.viewPDF(page, filename);
	}

	public WOActionResults printOrarioAction() throws IOException, InterruptedException {

		ObjectContext ec = application().objectContext();
		Expression expression = ExpressionFactory.inDbExp(OrarioLavoro.ID_PK_COLUMN, Integer.parseInt(request().stringFormValueForKey("pk")));
		OrarioLavoro r = ObjectSelect.query(OrarioLavoro.class, expression).selectFirst(ec);
		PrintOrario page = pageWithName(PrintOrario.class);
		page.selectedRecord = r;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMM");
		String filename = formatter.format(r.getDataDa()) + "-" + r.getTheLavoratore() + ".pdf";

		boolean html = request().stringFormValueForKey("html") != null && request().stringFormValueForKey("html").equals("true");
		if (html) {
			return page;
		}
		return PrincePDFUtils.viewPDF(page, filename);
	}

	public WOActionResults editAmministratoreAction() {
		ObjectContext ec = application().objectContext();
		Expression expression = ExpressionFactory.inDbExp(Amministratore.ID_PK_COLUMN, Integer.parseInt(request().stringFormValueForKey("pk")));
		Amministratore a = ObjectSelect.query(Amministratore.class, expression).selectFirst(ec);
		AmministratoreEditor page = pageWithName(AmministratoreEditor.class);
		page.selectedRecord = a;
		return page;
	}

}
