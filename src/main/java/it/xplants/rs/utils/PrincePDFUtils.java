package it.xplants.rs.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;

import org.apache.log4j.Logger;

import com.webobjects.appserver.WOComponent;
import com.webobjects.appserver.WOResponse;

import er.extensions.appserver.ERXResponse;
import er.extensions.foundation.ERXProperties;

public class PrincePDFUtils {
	private static final Logger log = Logger.getLogger(PrincePDFUtils.class);

	/*
	 * prince -v -o a.pdf --disallow-modify --disallow-copy --disallow-annotate
	 * http://192.168.101.199/demo.html
	 */

	private static String contentDispositionView = "inline";
	private static String contentDispositionDownload = "attachment";

	public static WOResponse viewPDF(WOComponent component, File pdf, String fileName) throws IOException, InterruptedException {
		return generateResponse(component, pdf, fileName, contentDispositionView);
	}

	public static WOResponse viewPDF(WOComponent component, String fileName) throws IOException, InterruptedException {

		return generateResponse(component, null, fileName, contentDispositionView);
	}

	public static File componentToPDF(WOComponent component) throws IOException, InterruptedException {
		return componentToPDF(component, null);
	}

	public static String princeCommand = ERXProperties.stringForKeyWithDefault("prince.command", "/usr/local/bin/prince");

	public static File componentToPDF(WOComponent component, File pdf) throws IOException, InterruptedException {
		if (pdf == null)
			pdf = File.createTempFile("componentToPdf", ".pdf");
		Runtime r = Runtime.getRuntime();
//		String princeCommand = it.baec.Application.isDevelopmentModeSafe() ? "/usr/local/bin/prince" : princeCommand;

		component.context().generateCompleteURLs();

		WOResponse response = component.generateResponse();
		File tmp = null;

		// if(log.isDebugEnabled()) tmp = new
		// File("/"+PasswordService.almostUniqueAndRandomString()+".html");
		// else
		tmp = File.createTempFile("temp", ".html");

		log.info("*** tmp html file: " + tmp.getAbsolutePath());

		String resp = response.contentString();
		resp = resp.replaceAll("href\\s?=\\s?\"/", "href = \"http://127.0.0.1/");
		resp = resp.replaceAll("src\\s?=\\s?\"/", "src = \"http://127.0.0.1/");
		PrintWriter out = new PrintWriter(tmp, "UTF-8");
		out.print(resp);
		out.close();

		String[] commands = new String[] { princeCommand, "-i", "html", /*"--disallow-annotate", "--disallow-copy", "--disallow-modify", */ "-o", pdf.getAbsolutePath(), tmp.getAbsolutePath() };
		if (log.isDebugEnabled()) {
			String command = "";
			for (String string : commands) {
				command = command + string + " ";
			}
			log.debug("command: " + tmp.getAbsolutePath());
		}

		Process p = r.exec(commands);
		p.waitFor();
		return pdf;
	}

	private static WOResponse generateResponse(WOComponent component, File pdf, String fileName, String contentDisposition) throws IOException, InterruptedException {

		pdf = componentToPDF(component, pdf);

		if (pdf != null && pdf.exists()) {

			ERXResponse erResponse = new ERXResponse();
			erResponse.setStatus(200);
			if (contentDisposition.equalsIgnoreCase(contentDispositionView))
				erResponse.setHeader("application/pdf", "Content-Type");
			else
				erResponse.setHeader("application/octet-stream", "Content-Type");

			erResponse.setHeader(contentDisposition + "; filename=\"" + fileName + "\"", "content-disposition");

			FileInputStream fileStream = new FileInputStream(pdf);
			erResponse.setContentStream(fileStream, 1024, pdf.length());
			return erResponse.generateResponse();
		}
		return new ERXResponse("not found", 400);
	}

	public static WOResponse downloadPDF(WOComponent component, String fileName) throws IOException, InterruptedException {

		return generateResponse(component, null, fileName, contentDispositionDownload);
	}

	public static WOResponse downloadPDF(WOComponent component, File pdf, String fileName) throws IOException, InterruptedException {

		return generateResponse(component, pdf, fileName, contentDispositionDownload);
	}

}
