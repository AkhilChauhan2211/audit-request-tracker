package com.example.audit;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class LocalAuditStub implements AuditStub {
    public String normalize(String raw) {
        try {
            URI uri = new URI(raw.trim());
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            if (!(scheme.equals("http") || scheme.equals("https")) || uri.getHost() == null
                    || uri.getUserInfo() != null || uri.getPort() > 65535) throw invalid();
            String rest = uri.getRawPath()
                    + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
            String port = uri.getPort() == -1 ? "" : ":" + uri.getPort();
            return scheme + "://" + uri.getHost().toLowerCase(Locale.ROOT) + port + (rest.equals("/") ? "" : rest);
        } catch (URISyntaxException e) {
            throw invalid();
        }
    }

    public String summarize(String url) {
        URI uri = URI.create(url);
        long depth = java.util.Arrays.stream(uri.getPath().split("/")).filter(s -> !s.isEmpty()).count();
        return "HTTPS: %s; host: %s; path depth: %d; query string: %s".formatted(
                uri.getScheme().equals("https") ? "yes" : "no", uri.getHost(), depth,
                uri.getQuery() == null ? "no" : "yes");
    }

    private ApiException invalid() {
        return ApiException.badRequest("url", "Enter a full http or https URL, such as https://example.com");
    }
}
