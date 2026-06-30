package it.xplants.rs.utils;

import com.webobjects.appserver.WOAssociation;
import com.webobjects.appserver.WOContext;
import com.webobjects.appserver.WOElement;
import com.webobjects.appserver.WOResponse;
import com.webobjects.foundation.NSDictionary;

import er.extensions.components._private.ERXSubmitButton;
import er.extensions.foundation.ERXPatcher.DynamicElementsPatches;

public class BSDynamicElementsPatches {

	public static class BSPopUpButton extends DynamicElementsPatches.PopUpButton {

		public BSPopUpButton(String arg0, NSDictionary arg1, WOElement arg2) {
			super(arg0, arg1, arg2);
		}

		@Override
		public void _appendClassAndIdToResponse(WOResponse response, WOContext context) {
			String className = classInContext(context);
			String id = idInContext(context);
			if (className != null && className.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "class", className + " form-control", false);
			} else {
				_appendTagAttributeAndValueToResponse(response, "class", "form-control", false);
			}
			if (id.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "id", id, false);
			}
			String style = styleInContext(context);
			if (style.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "style", style, false);
			}
			String title = titleInContext(context);
			if (title.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "title", title, false);
			}
		}
	}

	public static class BSTextField extends DynamicElementsPatches.TextField {

		public BSTextField(String arg0, NSDictionary arg1, WOElement arg2) {
			super(arg0, arg1, arg2);
		}

		@Override
		public void _appendClassAndIdToResponse(WOResponse response, WOContext context) {
			String className = classInContext(context);
			String id = idInContext(context);
			if (className != null && className.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "class", className + " form-control", false);
			} else {
				_appendTagAttributeAndValueToResponse(response, "class", "form-control", false);
			}
			if (id.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "id", id, false);
			}
			String style = styleInContext(context);
			if (style.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "style", style, false);
			}
			String title = titleInContext(context);
			if (title.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "title", title, false);
			}
		}
	}
	public static class BSPasswordField extends DynamicElementsPatches.PasswordField {

		public BSPasswordField(String arg0, NSDictionary arg1, WOElement arg2) {
			super(arg0, arg1, arg2);
		}

		@Override
		public void _appendClassAndIdToResponse(WOResponse response, WOContext context) {
			String className = classInContext(context);
			String id = idInContext(context);
			if (className != null && className.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "class", className + " form-control", false);
			} else {
				_appendTagAttributeAndValueToResponse(response, "class", "form-control", false);
			}
			if (id.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "id", id, false);
			}
			String style = styleInContext(context);
			if (style.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "style", style, false);
			}
			String title = titleInContext(context);
			if (title.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "title", title, false);
			}
		}
	}

	public static class BSText extends DynamicElementsPatches.Text {

		public BSText(String arg0, NSDictionary arg1, WOElement arg2) {
			super(arg0, arg1, arg2);
		}

		@Override
		public void _appendClassAndIdToResponse(WOResponse response, WOContext context) {
			String className = classInContext(context);
			String id = idInContext(context);
			if (className != null && className.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "class", className + " form-control", false);
			} else {
				_appendTagAttributeAndValueToResponse(response, "class", "form-control", false);
			}
			if (id.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "id", id, false);
			}
			String style = styleInContext(context);
			if (style.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "style", style, false);
			}
			String title = titleInContext(context);
			if (title.length() > 0) {
				_appendTagAttributeAndValueToResponse(response, "title", title, false);
			}
		}
	}

	public static class BSSubmitButton extends ERXSubmitButton {

		public BSSubmitButton(String arg0, NSDictionary<String, WOAssociation> nsdictionary, WOElement arg2) {
			super("button", nsdictionary, arg2);
		}


	    @Override
	    public void appendAttributesToResponse(WOResponse woresponse, WOContext wocontext) {
	    	appendConstantAttributesToResponse(woresponse, wocontext);
	    	appendNonURLAttributesToResponse(woresponse, wocontext);
	    	appendURLAttributesToResponse(woresponse, wocontext);
	       	String css = "";

	   		if (_class != null) {
				css = (String) _class.valueInComponent(wocontext.component());
			}

	    	if(_action != null) {
	    		css += " " + STYLE_PREFIX + _action.keyPath().replaceAll("\\W+", "");
	    	} else if(_directActionName != null) {
	    		css += " " + STYLE_PREFIX + _directActionName.valueInComponent(wocontext.component());
	    	}

	    	if (css != null && css.length() > 0) {
	    		boolean btnDefined  =
						css.contains("btn-secondary") ||
						css.contains("btn-info") ||
						css.contains("btn-danger") ||
						css.contains("btn-warning") ||
						css.contains("btn-inverse") ||
						css.contains("btn-primary") ||
						css.contains("btn-success") ||
						css.contains("btn-outline-secondary") ||
						css.contains("btn-outline-info") ||
						css.contains("btn-outline-danger") ||
						css.contains("btn-outline-warning") ||
						css.contains("btn-outline-inverse") ||
						css.contains("btn-outline-primary") ||
						css.contains("btn-outline-success");
				css = " btn" + (btnDefined ? " " + css : " btn-secondary " + css);
	    	}
	    	else{
	    		css += " btn btn-secondary ";
	    	}

	    	if(css.length() > 0) {
	    		woresponse._appendTagAttributeAndValue("class", css, false);
	    	}


	    	if (_id != null) {
	    		woresponse._appendTagAttributeAndValue("id", (String) _id.valueInComponent(wocontext.component()), false);
	    	}
	    	boolean shouldSubmitForm = (_shouldSubmitForm != null ? _shouldSubmitForm.booleanValueInComponent(wocontext.component()) : true);

	    	if(isDisabledInContext(wocontext)) {
	    		woresponse.appendContentCharacter(' ');
	    		woresponse._appendContentAsciiString("disabled=\"disabled\"");
	    	}
	    	_appendTypeAttributeToResponse(woresponse, wocontext);
	    	_appendValueAttributeToResponse(woresponse, wocontext);
	    	_appendNameAttributeToResponse(woresponse, wocontext);
	    	if(!shouldSubmitForm) {
	    		String action = wocontext.componentActionURL();
	    		woresponse._appendTagAttributeAndValue("onclick", "document.location.href='" + action + "'; return false;", false);
	    	}
	    }
	}
}
