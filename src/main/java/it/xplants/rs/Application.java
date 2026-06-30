package it.xplants.rs;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.apache.cayenne.ObjectContext;
import org.apache.cayenne.configuration.server.ServerRuntime;
import org.apache.cayenne.configuration.server.ServerRuntimeBuilder;

import com.webobjects.appserver.WOSession;
import com.webobjects.foundation.NSNumberFormatter;

import er.extensions.appserver.ERXApplication;
import er.extensions.foundation.ERXPatcher;
import it.xplants.rs.components.Main;
import it.xplants.rs.utils.BSDynamicElementsPatches;

public class Application extends ERXApplication {
	public static void main(String[] argv) {
		ERXApplication.main(argv, Application.class);
	}

	public NSNumberFormatter twoDecimals, noDecimals, oneDecimal, threeDecimals, twoDecimalsUS, threeDecimalsUS, fourDecimalsUS, fourDecimals;

	public Application() {
		setAllowsConcurrentRequestHandling(true);
		BigDecimal bg = new BigDecimal(30.99);
		_theImportoForfait = bg.setScale(2, RoundingMode.HALF_EVEN);
		noDecimals = new NSNumberFormatter();
		noDecimals.setThousandSeparator(".");
		noDecimals.setDecimalSeparator(",");
		noDecimals.setRoundingBehavior(NSNumberFormatter.RoundBankers);
		noDecimals.setPattern("0");

		oneDecimal = new NSNumberFormatter();
		oneDecimal.setThousandSeparator(".");
		oneDecimal.setDecimalSeparator(",");
		oneDecimal.setRoundingBehavior(NSNumberFormatter.RoundBankers);
		oneDecimal.setPattern("0.0");

		twoDecimals = new NSNumberFormatter();
		twoDecimals.setThousandSeparator(".");
		twoDecimals.setDecimalSeparator(",");
		twoDecimals.setRoundingBehavior(NSNumberFormatter.RoundBankers);
		twoDecimals.setPattern("0.00");

		threeDecimals = new NSNumberFormatter();
		threeDecimals.setThousandSeparator(".");
		threeDecimals.setDecimalSeparator(",");
		threeDecimals.setRoundingBehavior(NSNumberFormatter.RoundBankers);
		threeDecimals.setPattern("0.000");

		twoDecimalsUS = new NSNumberFormatter();
		twoDecimalsUS.setHasThousandSeparators(false);
		twoDecimalsUS.setRoundingBehavior(NSNumberFormatter.RoundBankers);
		twoDecimalsUS.setPattern("0.00");

		threeDecimalsUS = new NSNumberFormatter();
		threeDecimalsUS.setHasThousandSeparators(false);
		threeDecimalsUS.setRoundingBehavior(NSNumberFormatter.RoundBankers);
		threeDecimalsUS.setPattern("0.000");

		fourDecimalsUS = new NSNumberFormatter();
		fourDecimalsUS.setHasThousandSeparators(false);
		fourDecimalsUS.setRoundingBehavior(NSNumberFormatter.RoundBankers);
		fourDecimalsUS.setPattern("0.0000");

		fourDecimals = new NSNumberFormatter();
		fourDecimals.setThousandSeparator(".");
		fourDecimals.setDecimalSeparator(",");
		fourDecimals.setRoundingBehavior(NSNumberFormatter.RoundBankers);
		fourDecimals.setPattern("0.0000");

		ERXPatcher.setClassForName(BSDynamicElementsPatches.BSTextField.class, "WOTextField");
		ERXPatcher.setClassForName(BSDynamicElementsPatches.BSText.class, "WOText");
		ERXPatcher.setClassForName(BSDynamicElementsPatches.BSPopUpButton.class, "WOPopUpButton");
		ERXPatcher.setClassForName(BSDynamicElementsPatches.BSSubmitButton.class, "WOSubmitButton");
		ERXPatcher.setClassForName(BSDynamicElementsPatches.BSPasswordField.class, "WOPasswordField");

	}

	public final BigDecimal _theImportoForfait;

	public static final Application myApplication() {
		return (Application) application();
	}

	private ObjectContext objectContext;

	public ObjectContext objectContext() {
		if (objectContext == null) {
			objectContext = newObjectContext();
		}
		return objectContext;
	}

	public ObjectContext newObjectContext() {
		return serverRuntime().newContext();
	}

	private ServerRuntime serverRuntime;

	public ServerRuntime serverRuntime() {
		if (serverRuntime == null) {

			try {
				ServerRuntimeBuilder b = ServerRuntime.builder().addConfig("cayenne-project.xml");
				serverRuntime = b.build();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return serverRuntime;
	}

	/**
	 * Determines the WOSession class to instantiate.
	 * 
	 * @see com.webobjects.appserver.WOApplication#_sessionClass()
	 */
	@Override
	protected Class<? extends WOSession> _sessionClass() {
		return Session.class;
	}

	/**
	 * Install patches including ensuring that Main is correctly resolved at
	 * runtime.
	 * 
	 * @see er.extensions.appserver.ERXApplication#installPatches()
	 */
	@Override
	public void installPatches() {
		super.installPatches();
		ERXPatcher.setClassForName(Main.class, "Main");
	}

}
