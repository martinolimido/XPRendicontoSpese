package it.xplants.rs.components;

import com.webobjects.appserver.WOContext;

import er.extensions.components.ERXComponent;
import it.xplants.rs.Application;
import it.xplants.rs.Session;

public class BaseComponent extends ERXComponent {
	public BaseComponent(WOContext context) {
		super(context);
	}
	
	@Override
	public Application application() {
		return (Application)super.application();
	}
	
	@Override
	public Session session() {
		return (Session)super.session();
	}
}
