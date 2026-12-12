package cdpai.curlimpersonate;

import module java.base;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class DnsFallbackTest {
    /** The public resolvers are accepted by this libcurl and answer (needs the internet). */
    @Test void publicResolversWork() throws Exception {
        var r = new Http(Http.CHROME_152, 30).attempt("GET", "https://example.com/", List.of(), "", null, null, true).reply();
        assertEquals(200, r.getStatus());
    }

    /** A name nobody can resolve still fails with curl's own message, and does not switch the fallback on. */
    @Test void unresolvableNameKeepsOriginalError() {
        Http.usePublicDns = false;
        var x = assertThrows(IllegalStateException.class, () -> new Http(Http.CHROME_152, 30).get("https://no-such-host.invalid/", List.of(), ""));
        assertTrue(Http.dnsFailure(x), x.getMessage());
        assertFalse(Http.usePublicDns);
    }
}
