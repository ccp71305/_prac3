package Utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;

public class ResourceHelper {

    private static final Charset CHARSET_UTF_8 = Charset.forName("UTF-8");
    private static final XmlMapper xmlMapper;
    private static final ObjectMapper om = new ObjectMapper();

    static {
        xmlMapper = new XmlMapper();
        xmlMapper.registerModule(new JodaModule());
    }

    public static String getResourceAsString(String resource) throws IOException {
        try (InputStream inputStream = ResourceHelper.class.getClassLoader().getResourceAsStream(resource)) {
            return IOUtils.toString(inputStream, CHARSET_UTF_8);
        }
    }

    public static <T> T getXmlResourceAsObject(String resource, Class<T> type) throws IOException {
        try (InputStream inputStream = ResourceHelper.class.getClassLoader().getResourceAsStream(resource)) {
            return xmlMapper.readValue(inputStream, type);
        }
    }

    public static <T> T getResourceAsObject(String resource, Class<T> type) throws IOException {
        try (InputStream inputStream = ResourceHelper.class.getClassLoader().getResourceAsStream(resource)) {
            return om.readValue(inputStream, type);
        }
    }
}
