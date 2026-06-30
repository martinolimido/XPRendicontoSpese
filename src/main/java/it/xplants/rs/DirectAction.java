package it.xplants.rs;

import java.text.DecimalFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

import org.apache.cayenne.ObjectContext;
import org.apache.cayenne.exp.Expression;
import org.apache.cayenne.query.ObjectSelect;
import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.webobjects.appserver.WOActionResults;
import com.webobjects.appserver.WOApplication;
import com.webobjects.appserver.WORequest;
import com.webobjects.foundation.NSMutableArray;
import com.webobjects.foundation.NSMutableDictionary;

import er.extensions.appserver.ERXDirectAction;
import er.extensions.appserver.ERXRedirect;
import er.extensions.appserver.ERXResponse;
import er.javamail.ERJavaMail;
import it.xplants.rs.cayenne.Amministratore;
import it.xplants.rs.cayenne.Rendiconto;
import it.xplants.rs.cayenne.RendicontoRiga;
import it.xplants.rs.components.Main;

public class DirectAction extends ERXDirectAction {
	public DirectAction(WORequest request) {
		super(request);
	}

	@Override
	public WOActionResults defaultAction() {
		Main page = pageWithName(Main.class);
		page.searchAction();
		return page;
	}

	private static final Logger log = Logger.getLogger(DirectAction.class);

	public WOActionResults rigaAutocompleteAction() {
		if (existingSession() != null) {
			String q = request().stringFormValueForKey("term");
			String t = request().stringFormValueForKey("type");
			if (q != null && q.length() > 2) {
				Expression qualifier = RendicontoRiga.THE_CLIENTE.containsIgnoreCase(q).orExp(
						RendicontoRiga.THE_MOTIVAZIONE.containsIgnoreCase(q),
						RendicontoRiga.THE_LUOGO.containsIgnoreCase(q));
				Expression filterQualifier = RendicontoRiga.THE_RENDICONTO.dot(Rendiconto.THE_AMMINISTRATORE)
						.eq(session().amministratore);

				log.info(qualifier);
				log.info(filterQualifier);

				List<RendicontoRiga> righe = ObjectSelect
						.query(RendicontoRiga.class, qualifier, RendicontoRiga.THE_CLIENTE.ascs())
						.select(application().objectContext());

				righe = filterQualifier.filterObjects(righe);

				JSONArray array = new JSONArray();
				NSMutableArray<String> _array = new NSMutableArray<>();
				for (RendicontoRiga r : righe) {
					JSONObject o = new JSONObject();
					String km = application().noDecimals.format(r.getTheKM());
					String label = r.getTheCliente() + " " + r.getTheLuogo() + " " + km + " km - "
							+ r.getTheMotivazione() + " - "
							+ DecimalFormat.getInstance(Locale.ITALY).format(r.theTotaleRimborso()) + " EUR";
					if ("cliente".equalsIgnoreCase(t)) {
						try {
							o.put("value", r.getTheCliente());
						} catch (JSONException e) {
						}
					}
					if ("luogo".equalsIgnoreCase(t)) {
						try {
							o.put("value", r.getTheLuogo());
						} catch (JSONException e) {
						}
					}
					try {
						o.put("cliente", r.getTheCliente());
					} catch (JSONException e) {
					}
					try {
						o.put("motivazione", r.getTheMotivazione());
					} catch (JSONException e) {
					}
					try {
						o.put("luogo", r.getTheLuogo());
					} catch (JSONException e) {
					}
					try {
						o.put("km", km);
					} catch (JSONException e) {
					}
					try {
						o.put("label", label);
					} catch (JSONException e) {
					}
					String hash = o.toString();
					if (!_array.contains(hash)) {
						_array.add(o.toString());
						array.put(o);
					}
				}
				return new JSONResponse(array);
			}
		}
		return new ERXResponse(403);
	}

	public WOActionResults loginAction() {
		ERXRedirect redirect = pageWithName(ERXRedirect.class);
		redirect.setDirectActionName("default");
		if (existingSession() != null && session().amministratore != null) {
			redirect.setDirectActionClass("Nav");
			redirect.setIncludeSessionID(true);
			return redirect;
		}

		String email = request().stringFormValueForKey("email");
		String password = request().stringFormValueForKey("password");
		if (password != null && email != null && ERJavaMail.sharedInstance().isValidEmail(email)) {
			ObjectContext ec = application().objectContext();
			try {
				Amministratore amministratore = ObjectSelect.query(it.xplants.rs.cayenne.Amministratore.class,
						it.xplants.rs.cayenne.Amministratore.THE_EMAIL.eq(email)).selectFirst(ec);
				if (password.equals(amministratore.getThePassword())) {
					GregorianCalendar gc = (GregorianCalendar) GregorianCalendar.getInstance(Locale.ITALIAN);
					NSMutableDictionary<String, Object> dict = new NSMutableDictionary<>();
					dict.setObjectForKey(gc.get(Calendar.YEAR), "year");
					session().amministratore = amministratore;
					redirect.setDirectActionClass("Nav");
					redirect.setIncludeSessionID(true);
					redirect.setQueryParameters(dict);
					return redirect;
				}
				return pageWithName(Main.class.getName());
			} catch (Exception e) {
				e.printStackTrace();

			} finally {
			}
		}
		return defaultAction();

	}

	public Application application() {
		return (Application) WOApplication.application();
	}

	@Override
	public Session session() {
		return (Session) super.session();
	}
}
