/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.commons.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.stream.Stream;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.FileHandlingException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

/**
 * The type Xml file utils.
 */
public class XmlFileUtils {

	private final SchemaFactory xsdFactory = SchemaFactory.newInstance("http://www.w3.org/2001/XMLSchema");

	/**
	 * Write xml valid file.
	 *
	 * @param object      the object
	 * @param xsdPath     the xsd path
	 * @param xmlFilePath the destination file path
	 * @param objectClass the object class
	 * @throws BaseException the base exception
	 */
	public static void writeXMLToFile(final Object object, final Schema xsdPath, final String xmlFilePath, final Class<?>... objectClass)
			throws BaseException {

		LogHelper.log(LogAction.XML, "Marshalling XML file", LogSeverity.DEBUG);

		try (FileOutputStream fileOutput = new FileOutputStream(xmlFilePath)) {
			JAXBContext jaxbContext;
			jaxbContext = JAXBContext.newInstance(objectClass);
			Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
			jaxbMarshaller.setSchema(xsdPath);

			DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			DocumentBuilder db = dbf.newDocumentBuilder();
			Document document = db.newDocument();

			jaxbMarshaller.marshal(object, document);

			final TransformerFactory transformerFactory = TransformerFactory.newDefaultInstance();
			transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");

			final Transformer transformer = transformerFactory.newTransformer();

			transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			transformer.transform(new DOMSource(document), new StreamResult(fileOutput));

		} catch (JAXBException e) {
			throw new FileHandlingException("Output file is not a valid xml. Cause: " + e.getLocalizedMessage(), ErrorCode.ERROR_PARSING_FILE, e);
		} catch (ParserConfigurationException | TransformerException e) {
			throw new FileHandlingException("Unable to create XML file. Cause: " + e.getLocalizedMessage(), ErrorCode.ERROR_PARSING_FILE, e);
		} catch (IOException e) {
			throw new FileHandlingException("Filed to create xml output file. Cause: " + e.getLocalizedMessage(), ErrorCode.UNEXPECTED_ERROR, e);
		}
	}

	/**
	 * Parse xml t.
	 *
	 * @param <T>           the type parameter
	 * @param path          the path
	 * @param xsdPath       the xsd path
	 * @param mainClassType the main class type
	 * @param extraClasses  the extra classes
	 * @return the t
	 * @throws BaseException the exception
	 */
	public <T> T parseXML(final String path, final Schema xsdPath, final Class<T> mainClassType, final Class<?>... extraClasses)
			throws BaseException {

		File file = new File(path);
		return readXmlFile(file, xsdPath, mainClassType, extraClasses);

	}

	/**
	 * Read xml file t.
	 *
	 * @param <T>           the type parameter
	 * @param xml           the xml
	 * @param xsd           the xsd
	 * @param mainClassType the main class type
	 * @param extraClasses  the extra classes
	 * @return the t
	 * @throws BaseException the exception
	 */
	private <T> T readXmlFile(final File xml, final Schema xsd, final Class<T> mainClassType, final Class<?>... extraClasses) throws BaseException {
		try {

			LogHelper.log(LogAction.XML, "Unmarshalling XML file: " + xml.getPath(), LogSeverity.DEBUG);

			Class<?>[] contextClasses = Stream.concat(Stream.of(mainClassType), Arrays.stream(extraClasses)).toArray(Class[]::new);

			JAXBContext jaxbContext = JAXBContext.newInstance(contextClasses);

			Unmarshaller jaxbUnmarshaller = jaxbContext.createUnmarshaller();
			if (xsd != null) {
				jaxbUnmarshaller.setSchema(xsd);
			}

			SAXParserFactory spf = SAXParserFactory.newInstance();
			spf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			spf.setFeature("http://xml.org/sax/features/external-general-entities", false);
			spf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			spf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			spf.setNamespaceAware(true);
			Source xmlSource = new SAXSource(spf.newSAXParser().getXMLReader(), new InputSource(new FileInputStream(xml)));

			return mainClassType.cast(jaxbUnmarshaller.unmarshal(xmlSource));
		} catch (JAXBException | FileNotFoundException | ParserConfigurationException | SAXException e) {
			throw new FileHandlingException("The input file " + xml.getName() + " is not valid: " + e, ErrorCode.ERROR_PARSING_FILE, e);
		}

	}

	/**
	 * Validate file boolean.
	 *
	 * @param path the path
	 * @return the boolean
	 */
	public boolean validateFile(final String path) {
		File file = new File(path);

		return file.exists();
	}

	/**
	 * Gets schema.
	 *
	 * @param schemaFileName the schema file name
	 * @return the schema
	 * @throws BaseException the ech base exception
	 */
	public Schema getSchema(String schemaFileName) throws BaseException {

		URL schemaUrl = getClass().getResource(schemaFileName);

		if (schemaUrl == null) {
			throw new BaseException("Unable to load schema: " + schemaFileName, ErrorCode.FILE_NOT_FOUND);
		}

		Schema schema;

		try {
			schema = xsdFactory.newSchema(schemaUrl);
		} catch (SAXException e) {
			throw new BaseException("Unable to load schema: " + schemaFileName, ErrorCode.FILE_NOT_FOUND, e);
		}

		return schema;
	}
}
