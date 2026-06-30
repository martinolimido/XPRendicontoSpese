package it.xplants.rs;

import java.util.Collection;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.webobjects.appserver.WOContext;
import com.webobjects.appserver.WOResponse;

import er.extensions.appserver.ERXResponse;

public class JSONResponse extends ERXResponse {

	private String jsonpCallback = null;

	public JSONResponse() {
		super();
	}

	public JSONResponse(String content) {
		super(content);
	}

	public JSONResponse(WOContext c) {
		super(c);
	}

	public JSONResponse(String content, int status) {
		super(content, status);
	}

	public JSONResponse(JSONObject o) {
		super(o.toString(), 200);
	}

	public JSONResponse(JSONArray o) {
		super(o.toString(), 200);
	}

	public JSONResponse(String cb, Map<String, Object> obj) {
		super();
		JSONObject json = new JSONObject(obj);
		setContent(json.toString());
		jsonpCallback = cb;
	}

	public JSONResponse(String cb, Map<String, Object> obj, int status) {
		super(null, status);
		JSONObject json = new JSONObject(obj);
		setContent(json.toString());
		jsonpCallback = cb;
	}

	Integer indent = null;
	public String charset = null;

	JSONObject o = null;

	public JSONResponse(Map<String, Object> obj) {
		super();
		JSONObject json = new JSONObject(obj);
		_setContent(json);
	}

	public JSONResponse(Collection<? extends Object> col) {
		super();
		JSONArray json = new JSONArray(col);
		setContent(json.toString());
	}

	public JSONResponse(Map<String, Object> obj, String cs) {
		super();
		charset = cs;
		JSONObject json = new JSONObject(obj);
		_setContent(json);
	}

	public JSONResponse(Map<String, Object> obj, String cs, Integer i) {
		super();
		indent = i;
		charset = cs;
		JSONObject json = new JSONObject(obj);
		_setContent(json);
	}

	public JSONResponse(Map<String, Object> obj, int status) {
		super(null, status);
		JSONObject json = new JSONObject(obj);
		_setContent(json);
	}

	private void _setContent(JSONObject obj) {
		if (indent != null)
			try {
				setContent(obj.toString(indent.intValue()));
			} catch (JSONException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		else
			setContent(obj.toString());
	}

	private void _setContent(String obj) {
		setContent(obj);
	}

	public void setJsonpCallback(String cb) {
		this.jsonpCallback = cb;
	}

	public String jsonpCallback() {
		return jsonpCallback;
	}

	public WOResponse generateResponse() {
		ERXResponse resp = (ERXResponse) super.generateResponse();

		String contentType = "application/json";

		if (jsonpCallback() != null) {
			String content = jsonpCallback() + "(" + contentString() + ");";
			setContent(content);
			// resp.setHeader("application/json", "Content-Type");
		}
		// else
		// resp.setHeader("text/javascript", "Content-Type");

		if (charset != null)
			contentType = contentType + ";charset=" + charset;
		resp.setHeader(contentType, "Content-Type");

		return resp;
	}
}
