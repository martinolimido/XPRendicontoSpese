package it.xplants.rs.components;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.cayenne.DataRow;
import org.apache.cayenne.ObjectContext;
import org.apache.cayenne.exp.Expression;
import org.apache.cayenne.query.ColumnSelect;
import org.apache.cayenne.query.ObjectSelect;
import org.apache.cayenne.query.SQLSelect;
import org.apache.log4j.Logger;

import com.webobjects.appserver.WOActionResults;
import com.webobjects.appserver.WOContext;
import com.webobjects.foundation.NSArray;
import com.webobjects.foundation.NSMutableArray;
import com.webobjects.foundation.NSMutableDictionary;
import com.webobjects.foundation.NSNumberFormatter;

import er.extensions.appserver.ERXRedirect;
import it.xplants.rs.Application;
import it.xplants.rs.cayenne.Amministratore;
import it.xplants.rs.cayenne.Automezzo;
import it.xplants.rs.cayenne.Destinazione;
import it.xplants.rs.cayenne.Rendiconto;
import it.xplants.rs.cayenne.RendicontoRiga;
import it.xplants.rs.utils.DateTools;
import it.xplants.rs.utils.LocalDateHelper;

public class RendicontoEditor extends BaseComponent {
	public RendicontoEditor(WOContext context) {
		super(context);
	}

	public boolean mostraColonneExtra;

	public Rendiconto selectedRecord;
	public RendicontoRiga currentRiga;
	public Automezzo currentAutomezzo;
	public Destinazione currentDestinazione;
	public Destinazione selectedDestinazione;
	private NSMutableArray<RendicontoRiga> theRigheOrdinate;
	private NSArray<Automezzo> theAutomezzi;

	public NSArray<Automezzo> theAutomezzi() {
		if (theAutomezzi == null) {
			theAutomezzi = Automezzo.fetchAllAutomezzos(selectedRecord.getObjectContext(),
					Automezzo.THE_AUTOMEZZO.ascInsensitives());
		}
		return theAutomezzi;
	}

	public String importazioneTXT;

	public boolean importazioneFlagIncluso;

	public WOActionResults saveChangesAction() {
		selectedRecord.getObjectContext().commitChanges();
		selectedRecord.updateTotali();
		daysPerMonths = null;
		theRigheOrdinate = null;
		return null;
	}

	public WOActionResults saveChangesGoBackAction() {
		selectedRecord.getObjectContext().commitChanges();
		selectedRecord.updateTotali();
		theRigheOrdinate = null;
		daysPerMonths = null;
		ERXRedirect page = pageWithName(ERXRedirect.class);
		page.setDirectActionName("default");
		page.setIncludeSessionID(true);
		NSMutableDictionary<String, Object> dict = new NSMutableDictionary<>();
		dict.setObjectForKey(DateTools.get(selectedRecord.getDataFine(), GregorianCalendar.YEAR), "year");
		page.setQueryParameters(dict);
		return page;
	}

	public String rowClass() {
		if (currentRiga != null) {
			if (currentRiga.getTheKM() != null && currentRiga.getTheKM().doubleValue() > 0
					&& currentRiga.getTheMotivazione() != null && currentRiga.getTheMotivazione().length() > 0) {
				return !currentRiga.isFlagInclusoNelRendiconto() ? "table-warning" : "table-success";
			} else {
				if (!currentRiga.isFlagInclusoNelRendiconto()) {
					return "table-warning";
				}
				return "table-muted";
			}
		}
		return null;
	}

	public WOActionResults addRigaAction() {

		RendicontoRiga riga = selectedRecord.getObjectContext().newObject(RendicontoRiga.class);
		// new NSTimestamp(), selectedRecord.getDataFine(), true, false,
		// BigDecimal.ZERO, "Cliente", BigDecimal.ZERO, BigDecimal.ZERO, "Luogo",
		// BigDecimal.ZERO, BigDecimal.ZERO, selectedRecord);

		// Cerca ultima data evento e aggiungi un giorno, se sabato o domenica, vado a
		// lunedì
		LocalDate lastDate = null;
		if (theRigheOrdinate != null && theRigheOrdinate.size() > 0) {
			lastDate = theRigheOrdinate.get(0).getDataEvento();
		} else {
			lastDate = selectedRecord.getDataInizio();
		}
		if (lastDate == null) {
			lastDate = LocalDate.now();
		}
		if (lastDate.getDayOfWeek() == DayOfWeek.FRIDAY) { // ven
			lastDate = lastDate.plusDays(3);
		} else if (lastDate.getDayOfWeek() == DayOfWeek.SATURDAY) { // sabato
			lastDate = lastDate.plusDays(2);
		} else {
			lastDate = lastDate.plusDays(1);
		}
		riga.setDataCreazione(LocalDateTime.now());
		riga.setFlagInclusoNelRendiconto(true);
		riga.setFlagRimborsoFortettario(true);
		riga.setDataEvento(lastDate);
		riga.setTheCliente("Cliente");
		riga.setTheKM(BigDecimal.ZERO);
		riga.setTheAltriTrasporti(BigDecimal.ZERO);
		riga.setTheHotel(BigDecimal.ZERO);
		riga.setThePasti(BigDecimal.ZERO);
		riga.setTheRendiconto(selectedRecord);
		riga.setTheLuogo("Luogo");
		riga.setThePedaggi(BigDecimal.ZERO);
		riga.setTheImportoForfait(getTempForfait());

		theRigheOrdinate.add(0, riga);
		return null;
	}

	public NSMutableArray<RendicontoRiga> theRigheOrdinate() {
		if (theRigheOrdinate == null) {
			theRigheOrdinate = new NSMutableArray<>(
					RendicontoRiga.DATA_EVENTO.descs().orderedList(selectedRecord.getTheRighe()));
		}
		return theRigheOrdinate;
	}

	public boolean dateExists() {
		LocalDate d = currentRiga.getDataEvento();
		Expression qualifier = RendicontoRiga.DATA_EVENTO.eq(d).andExp(RendicontoRiga.THE_RENDICONTO
				.dot(Rendiconto.ID_AMMINISTRATORE).eq(selectedRecord.getTheAmministratore().primaryKey()));
		ColumnSelect<Long> c = ObjectSelect.query(RendicontoRiga.class).where(qualifier).count();
		List<Long> counts = c.select(application().objectContext());
		return counts != null && counts.size() > 0 ? counts.get(0) > 1l : false;
	}

	public boolean dateIsSunday() {
		LocalDate d = currentRiga.getDataEvento();
		if (d != null) {
			int da = DateTools.get(d, GregorianCalendar.DAY_OF_WEEK);
			return da == GregorianCalendar.SUNDAY;
		}
		return false;
	}

	private List<DataRow> daysPerMonths;

	public DataRow currentDaysPerMonth;

	public List<DataRow> daysPerMonths() {
		if (daysPerMonths == null) {

			daysPerMonths = SQLSelect.dataRowQuery(
					"select MONTH(dataEvento) as mese, COUNT(*) as giorni from RendicontoRiga where RendicontoRiga.flagInclusoNelRendiconto = true AND RendicontoRiga.idRendicontoMensile = "
							+ selectedRecord.primaryKey() + " group by MONTH(dataEvento);")
					.select(application().objectContext());

		}
		return daysPerMonths;
	}

	public String currentDaysPerMonthMeseLabel() {
		Number mese = (Number) currentDaysPerMonth.get("mese");
		if (mese != null) {
			return DateTools.monthName(mese.intValue());
		}
		return null;
	}

	public WOActionResults importaRigheAction() {
		if (importazioneTXT != null) {
			// 03/01/2018 Guastalla (RE) Easycolor - Gestionale 66 22,72 € 46,48
			// 69,20 €
			// 09/01/2018 Guastalla (RE) Easycolor - CMS 66 22,72 € 46,48
			// 69,20 €
			// 11/01/2018 Guastalla (RE) Easycolor - Nuovi progetti 66 22,72 €
			// 46,48 69,20 €
			// 13/01/2018 Piacenza Manutenzione ordinaria - Sala server 196
			// 67,47 € 46,48 113,95 €
			// 16/01/2018 Guastalla (RE) Easycolor - Preventivo cliente 66
			// 22,72 € 46,48 69,20 €
			// 18/01/2018 Padova Pallino - SKODA 280 96,38 € 46,48 142,86 €
			// 19/01/2018 Padova Pallino - DWA 280 96,38 € 46,48 142,86 €
			// 23/01/2018 Guastalla (RE) Campbell - Preventivo cliente 66
			// 22,72 € 46,48 69,20 €
			// 24/01/2018 Guastalla (RE) Easycolor - Formazione CMS 66 22,72 €
			// 46,48 69,20 €
			// 25/01/2018 Guastalla (RE) Easycolor - Gestionale 66 22,72 € 46,48
			// 69,20 €
			// 29/01/2018 Guastalla (RE) Litocolor - Preventivo cliente 66
			// 22,72 € 46,48 69,20 €
			BufferedReader bufReader = new BufferedReader(new StringReader(importazioneTXT));
			String line = null;
			SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy");
			try {
				while ((line = bufReader.readLine()) != null) {
					line = line.replace(" €", "");
					for (int i = 0; i < 10; i++) {
						line = line.replace("\t\t", "\t0,00\t");
					}
					System.out.println(line);

					String[] cols = line.split("\t");
					String date = extract(cols, 0);
					LocalDate dataEvento = null;
					if (date != null) {
						try {
							dataEvento = df.parse(date).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
						} catch (ParseException e) {
							e.printStackTrace();
						}
					}
					if (dataEvento != null) {
						RendicontoRiga riga = application().objectContext().newObject(RendicontoRiga.class);
						// RendicontoRiga riga =
						// RendicontoRiga.createRendicontoRiga(selectedRecord.getObjectContext(), new
						// NSTimestamp(), dataEvento, importazioneFlagIncluso, true, BigDecimal.ZERO,
						// "Cliente", BigDecimal.ZERO, BigDecimal.ZERO, "Luogo", BigDecimal.ZERO,
						// BigDecimal.ZERO, selectedRecord);
						riga.setDataCreazione(LocalDateTime.now());
						riga.setDataEvento(dataEvento);
						riga.setTheRendiconto(selectedRecord);
						String luogo = cols[1];
						String cliente = cols[2];
						String motivazione = null;
						if (cliente.contains(" - ")) {
							String tempCliente = cliente.split(" - ")[0];
							motivazione = cliente.split(" - ")[1];
							cliente = tempCliente;
						} else if (cols.length == 12) {
							motivazione = cols[11];
						}
						riga.setTheLuogo(luogo);
						riga.setTheMotivazione(motivazione);
						riga.setTheCliente(cliente);

						riga.setTheKM(number(cols, 3));
						riga.setThePedaggi(number(cols, 5));
						riga.setTheAltriTrasporti(number(cols, 6));
						riga.setThePasti(number(cols, 7));
						riga.setTheHotel(number(cols, 8));
						BigDecimal ff = number(cols, 9);
						riga.setTheImportoForfait(getTempForfait());
						if (ff.doubleValue() <= 0) {
							riga.setFlagRimborsoFortettario(false);
						} else {
							riga.setFlagRimborsoFortettario(true);
						}
						riga.setFlagInclusoNelRendiconto(importazioneFlagIncluso);
					}
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
			importazioneFlagIncluso = false;
			importazioneTXT = null;
			theRigheOrdinate = null;
		}
		return null;
	}

	public WOActionResults deleteRigaAction() {
		selectedRecord.removeFromTheRighe(currentRiga);
		selectedRecord.getObjectContext().deleteObject(currentRiga);
		theRigheOrdinate.remove(currentRiga);
		return null;
	}

	private final static Logger log = Logger.getLogger(RendicontoEditor.class);

	public WOActionResults cercaTutteLeRigheDaRendicontareAction() {
		if (session().currentRendiconto == null)
			throw new Error("In sessione non è presente il rendiconto");
		Rendiconto inSession = selectedRecord.getObjectContext().localObject(session().currentRendiconto);
		Expression e = RendicontoRiga.DATA_EVENTO.gte(selectedRecord.getDataInizio())
				.andExp(RendicontoRiga.DATA_EVENTO.lte(selectedRecord.getDataFine()));
		e = e.andExp(
				RendicontoRiga.THE_RENDICONTO.ne(inSession), 
				RendicontoRiga.THE_RENDICONTO_ORIGINALE.ne(inSession)
				
				.orExp(RendicontoRiga.THE_RENDICONTO_ORIGINALE.isNull()));
		e = e.andExp(RendicontoRiga.FLAG_INCLUSO_NEL_RENDICONTO.isFalse());

		log.info("Expression cercaTutteLeRigheDaRendicontareAction " + e);

		List<RendicontoRiga> rr = ObjectSelect.query(RendicontoRiga.class).where(e)
				.orderBy(RendicontoRiga.DATA_EVENTO.ascs()).select(selectedRecord.getObjectContext());

		log.info("Size of rr " + rr.size());
		for (RendicontoRiga r : rr) {
			if (r.getTheRendiconto().getIdAmministratore() == selectedRecord.getIdAmministratore()) {
				if (!r.isFlagInclusoNelRendiconto()) {
					log.info("Aggiungo " + r.primaryKey());
					r.setTheRendicontoOriginale(r.getTheRendiconto());
					r.setTheRendiconto(inSession);
					r.setFlagInclusoNelRendiconto(true);
					selectedRecord.getObjectContext().commitChanges();
				} else {
					log.info("Ignoro perché incluso " + r.primaryKey());

				}
			} else {
				log.info("Ignoro amministratore " + r.primaryKey());

			}
		}
		RendicontoEditor page = pageWithName(RendicontoEditor.class);
		page.selectedRecord = selectedRecord;
		return page;
	}

	public WOActionResults eliminaRendicontoAction() {
		if (theRigheOrdinate().size() == 0) {
			ObjectContext oc = selectedRecord.getObjectContext();
			oc.deleteObject(selectedRecord);
			oc.commitChanges();
			ERXRedirect page = pageWithName(ERXRedirect.class);
			page.setDirectActionName("default");
			page.setIncludeSessionID(true);
			return page;
		}
		return null;
	}

	public WOActionResults addToRendicontoAction() {
		if (righeDaTrasferire.size() > 0) {
			Rendiconto currentRendiconto = null;
			if (session().currentRendiconto != null) {
				currentRendiconto = session().currentRendiconto;
			} else {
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
				currentRendiconto = application().objectContext().newObject(Rendiconto.class);

				// currentRendiconto = Rendiconto.createRendiconto(ec, new NSTimestamp(),
				// dataFine, dataInizio, false, theAmministratore, theAutomezzo);
				currentRendiconto.setDataCreazione(LocalDateTime.now());
				currentRendiconto.setDataFine(dataFine);
				currentRendiconto.setDataInizio(dataInizio);
				currentRendiconto.setFlagMostraColonneExtra(false);
				currentRendiconto.setTheAmministratore(theAmministratore);
				currentRendiconto.setTheAutomezzo(theAutomezzo);
				currentRendiconto.setDataPresentazione(dataFine);
			}

			for (RendicontoRiga r : righeDaTrasferire) {
				if (!r.isFlagInclusoNelRendiconto()) {
					r.setTheRendiconto(currentRendiconto);
					r.setFlagInclusoNelRendiconto(true);
					r.setTheRendicontoOriginale(selectedRecord);
				}
			}
			currentRendiconto.getObjectContext().commitChanges();
			session().currentRendiconto = currentRendiconto;

			RendicontoEditor page = pageWithName(RendicontoEditor.class);
			page.selectedRecord = currentRendiconto;
			return page;
		}
		return null;
	}

	public WOActionResults putInSessionAction() {
		session().currentRendiconto = selectedRecord;
		return null;
	}

	private static String extract(String[] cols, int index) {
		if (index < cols.length) {
			String s = cols[index];
			if (!" ".equals(s) && s.length() > 0)
				return s.trim();
		}
		return null;

	}

	private static BigDecimal number(String[] cols, int index) {
		if (index < cols.length) {
			String s = cols[index];
			if (!" ".equals(s) && s.length() > 0) {
				s = s.replace(",", ".").replace(" ", "").replaceAll("[^0-9\\.]+", "");
				try {
					return new BigDecimal(s);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		return null;

	}

	public BigDecimal kmMancanti() {
		return session().amministratore.getTheKMMeseTeorici().subtract(selectedRecord.theTotaleKM());
	}

	public BigDecimal ggMancanti() {
		BigDecimal count = new BigDecimal(theRigheOrdinate().count());
		BigDecimal v = session().amministratore.getTheGiornateMensiliTeorici().subtract(count);
		v = v.setScale(0, RoundingMode.HALF_UP);
		if (v.compareTo(BigDecimal.ZERO) == 0)
			return BigDecimal.ZERO;
		return v;
	}

	private BigDecimal _tempForfait;

	public BigDecimal getTempForfait() {
		if (_tempForfait == null) {
			_tempForfait = session().amministratore.getRimborsoForfaittario() != null
					? session().amministratore.getRimborsoForfaittario()
					: Application.myApplication()._theImportoForfait;
		}
		return _tempForfait;
	}

	public WOActionResults updateAllRigaConFortaitAction() {
		for (RendicontoRiga r : theRigheOrdinate()) {
			r.setTheImportoForfait(getTempForfait());
		}
		return null;
	}

	private List<RendicontoRiga> righeDaTrasferire = new ArrayList<>();

	public boolean currentRigaSelected() {
		return righeDaTrasferire.contains(currentRiga);
	}

	public void setCurrentRigaSelected(boolean currentRigaSelected) {
		if (currentRigaSelected)
			righeDaTrasferire.add(currentRiga);
		else
			righeDaTrasferire.remove(currentRiga);
	}

	public Object currentDaysPerMonthGiorni() {
		return currentDaysPerMonth.get("giorni");
	}

	public String currentRigaDataEvento() {
		return LocalDateHelper.standardFormat(currentRiga.getDataEvento());
	}

	public void setCurrentRigaDataEvento(String currentRigaDataEvento) {
		LocalDate p = LocalDateHelper.parse(currentRigaDataEvento);
		currentRiga.setDataEvento(p);
	}

	public String dataInizio() {
		return LocalDateHelper.standardFormat(selectedRecord.getDataInizio());
	}

	public Integer theYear() {
		return LocalDateHelper.intYyyy(selectedRecord.getDataInizio());
	}

	public void setDataInizio(String dataInizio) {
		LocalDate p = LocalDateHelper.parse(dataInizio);
		selectedRecord.setDataInizio(p);
	}

	public String dataFine() {
		return LocalDateHelper.standardFormat(selectedRecord.getDataFine());
	}

	public String dataFineAnno() {
		return selectedRecord.getDataFine().getYear() + "";
	}

	public void setDataFine(String dataFine) {
		LocalDate p = LocalDateHelper.parse(dataFine);
		selectedRecord.setDataFine(p);
	}

	public String dataPresentazione() {
		return LocalDateHelper.standardFormat(selectedRecord.getDataPresentazione());
	}

	public void setDataPresentazione(String dataPresentazione) {
		LocalDate p = LocalDateHelper.parse(dataPresentazione);
		selectedRecord.setDataPresentazione(p);
	}
}