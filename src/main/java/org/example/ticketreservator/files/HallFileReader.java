package org.example.ticketreservator.files;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javax.xml.XMLConstants;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.sax.SAXSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.xml.XmlMapper;

@Component
class HallFileReader {
    private final JsonMapper json = JsonMapper.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT).build();
    private final XmlMapper xml = XmlMapper.builder().build();
    private final Schema schema;

    HallFileReader() throws SAXException {
        var factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        schema = factory.newSchema(HallFileReader.class.getResource("/files/halls.xsd"));
    }

    HallFile read(MultipartFile upload) throws IOException {
        if (upload.isEmpty()) {
            throw invalid("The file is empty");
        }
        String filename = upload.getOriginalFilename();
        String name = filename == null ? "" : filename.toLowerCase(Locale.ROOT);
        try {
            if (name.endsWith(".json")) {
                return json.readValue(upload.getBytes(), HallFile.class);
            }
            if (name.endsWith(".xml")) {
                byte[] bytes = upload.getBytes();
                validateXml(bytes);
                HallFile file = xml.readValue(bytes, HallFile.class);
                return file.halls() == null ? new HallFile(List.of()) : file;
            }
        } catch (JacksonException ex) {
            throw invalid("Invalid hall file " + ex.getPathReference() + ": " + ex.getOriginalMessage());
        }
        throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Expected a .json or .xml file");
    }

    private void validateXml(byte[] bytes) throws IOException {
        try {
            var factory = SAXParserFactory.newDefaultInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            var reader = factory.newSAXParser().getXMLReader();
            schema.newValidator().validate(new SAXSource(reader, new InputSource(new ByteArrayInputStream(bytes))));
        } catch (SAXParseException ex) {
            throw invalid("Invalid hall XML at line " + ex.getLineNumber() + ", column "
                    + ex.getColumnNumber() + ": " + ex.getMessage());
        } catch (javax.xml.parsers.ParserConfigurationException | SAXException ex) {
            throw new IllegalStateException("Could not validate hall XML", ex);
        }
    }

    private static ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
