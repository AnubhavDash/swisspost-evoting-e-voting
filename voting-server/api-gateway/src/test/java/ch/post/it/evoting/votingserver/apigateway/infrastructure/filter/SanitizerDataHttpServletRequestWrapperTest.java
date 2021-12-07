package ch.post.it.evoting.votingserver.apigateway.infrastructure.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.UnsupportedEncodingException;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.junit.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mockito;

public class SanitizerDataHttpServletRequestWrapperTest {

	HttpServletRequest req = Mockito.mock(HttpServletRequest.class);

	@Test
	@DisplayName("Check sanitized CSV")
	public void checkSanitizedCSV() {
		try {
			SanitizerDataHttpServletRequestWrapper.checkIfCSVIsSanitized("a ,b ,c,d,e,f,g,h,i");
			SanitizerDataHttpServletRequestWrapper.checkIfCSVIsSanitized("a;b;c;d ; e;f");
			SanitizerDataHttpServletRequestWrapper.checkIfCSVIsSanitized("baba;[\"{\\\"publicKey\\\":{\\\"zpSubgroup\\\":{\\\"g\\\":\\\"Aw==\\\"");
		} catch (Exception e) {
			fail("Error occurred");
		}
	}

	@Test
	@DisplayName("Check not sanitized CSV")
	public void checkNotSanitizedCSV() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> SanitizerDataHttpServletRequestWrapper.checkIfCSVIsSanitized("a, <script src='toto.js> , c"));
		assertEquals("Data is not valid at CSV element", exception.getMessage());
	}

	@Test
	@DisplayName("Null query string then empty query map")
	public void nullQueryStringIsOK() throws UnsupportedEncodingException {
		SanitizerDataHttpServletRequestWrapper sanitizer = new SanitizerDataHttpServletRequestWrapper(req);

		Map<String, String[]> map = sanitizer.getQueryMap(null);
		assertTrue(map.isEmpty());
	}

	@Test
	@DisplayName("Empty query string then empty query map")
	public void emptyQueryStringIsOK() throws UnsupportedEncodingException {
		SanitizerDataHttpServletRequestWrapper sanitizer = new SanitizerDataHttpServletRequestWrapper(req);

		Map<String, String[]> map = sanitizer.getQueryMap("");
		assertTrue(map.isEmpty());
	}

	@Test
	@DisplayName("Not valid query string then empty query map")
	public void notValidQueryStringThenEmptyQueryMap() throws UnsupportedEncodingException {
		SanitizerDataHttpServletRequestWrapper sanitizer = new SanitizerDataHttpServletRequestWrapper(req);

		Map<String, String[]> notValid1 = sanitizer.getQueryMap("p");
		assertTrue(notValid1.isEmpty());

		Map<String, String[]> notValid2 = sanitizer.getQueryMap("=");
		assertTrue(notValid2.isEmpty());

		Map<String, String[]> notValid3 = sanitizer.getQueryMap("=x");
		assertTrue(notValid3.isEmpty());

		Map<String, String[]> notValid4 = sanitizer.getQueryMap("=&p");
		assertTrue(notValid4.isEmpty());
	}

	@Test
	@DisplayName("Not valid and valid query string then populated query map")
	public void notValidAndValidQueryStringThenPopulatedQueryMap() throws UnsupportedEncodingException {
		SanitizerDataHttpServletRequestWrapper sanitizer = new SanitizerDataHttpServletRequestWrapper(req);

		Map<String, String[]> notValidAndValid = sanitizer.getQueryMap("p&p2=v2");
		assertEquals(1, notValidAndValid.size());
		String[] values = notValidAndValid.get("p2");
		assertEquals(1, values.length);
		assertEquals("v2", values[0]);

		Map<String, String[]> notValidAndValid2 = sanitizer.getQueryMap("=&p==");
		assertEquals(1, notValidAndValid2.size());
		String[] values2 = notValidAndValid2.get("p");
		assertEquals(1, values2.length);
		assertEquals("=", values2[0]);
	}

	@Test
	@DisplayName("Valid query string then populated query map")
	public void validQueryStringThenPopulatedQueryMap() throws UnsupportedEncodingException {
		SanitizerDataHttpServletRequestWrapper sanitizer = new SanitizerDataHttpServletRequestWrapper(req);

		Map<String, String[]> valid1 = sanitizer.getQueryMap("p=");
		assertEquals(1, valid1.size());
		String[] values1 = valid1.get("p");
		assertEquals(1, values1.length);
		assertTrue(values1[0].isEmpty());

		Map<String, String[]> valid2 = sanitizer.getQueryMap("p=v");
		assertEquals(1, valid2.size());
		String[] values2 = valid2.get("p");
		assertEquals(1, values2.length);
		assertEquals("v", values2[0]);

		Map<String, String[]> valid3 = sanitizer.getQueryMap("p=v&p2=v2");
		assertEquals(2, valid3.size());
		String[] values3 = valid3.get("p2");
		assertEquals(1, values3.length);
		assertEquals("v2", values3[0]);

		Map<String, String[]> valid4 = sanitizer.getQueryMap("p==");
		assertEquals(1, valid4.size());
		String[] values4 = valid4.get("p");
		assertEquals(1, values4.length);
		assertEquals("=", values4[0]);

		Map<String, String[]> valid5 = sanitizer.getQueryMap("p=v&=v2");
		assertEquals(1, valid5.size());
		String[] values5 = valid5.get("p");
		assertEquals(1, values5.length);
		assertEquals("v", values5[0]);
	}

}
