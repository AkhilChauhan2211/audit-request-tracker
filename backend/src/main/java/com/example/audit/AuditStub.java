package com.example.audit;
public interface AuditStub {
    /** Returns the normalised URL, or throws a 400 ApiException. */
    String normalize(String url);
    /** Same input always gives the same output. No network access. */
    String summarize(String normalizedUrl);
}
