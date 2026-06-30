package it.xplants.rs.cayenne;

import java.util.List;

import org.apache.cayenne.ObjectContext;
import org.apache.cayenne.exp.Expression;
import org.apache.cayenne.query.ObjectSelect;
import org.apache.cayenne.query.Ordering;

import com.webobjects.foundation.NSArray;

import it.xplants.rs.Application;
import it.xplants.rs.cayenne.auto._Automezzo;

public class Automezzo extends _Automezzo {
	public static NSArray<Automezzo> fetchAutomezzos(ObjectContext ec, Expression q, List<Ordering> s) {
		return new NSArray<Automezzo>(ObjectSelect.query(Automezzo.class).where(q).orderBy(s).select(ec));
	}

	public static NSArray<Automezzo> fetchAllAutomezzos(ObjectContext ec, List<Ordering> s) {
		return new NSArray<Automezzo>(ObjectSelect.query(Automezzo.class).orderBy(s).select(ec));
	}

	private static final long serialVersionUID = 1L;

	public String displayString() {
		return (isObsoleto() ? "* " : "") + "[" + ((Application) Application.application()).threeDecimals.format(getTheCostoKM()) + " EUR/km] " + getTheAutomezzo();
	}

	public Integer primaryKey() {
		return (getObjectId() != null && !getObjectId().isTemporary()) ? (Integer) getObjectId().getIdSnapshot().get(ID_PK_COLUMN) : null;
	}
}
