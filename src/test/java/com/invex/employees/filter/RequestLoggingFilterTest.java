package com.invex.employees.filter;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class RequestLoggingFilterTest {

    private final RequestLoggingFilter filter = new RequestLoggingFilter();

    @Test
    void describeHeaders_masksCredentialsAndKeepsTheRest() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/employees");
        request.addHeader("Authorization", "Bearer secret-token");
        request.addHeader("Accept", "application/json");

        String headers = RequestLoggingFilter.describeHeaders(request);

        assertThat(headers).contains("Authorization=****", "Accept=application/json")
                .doesNotContain("secret-token");
    }

    @Test
    void doFilter_letsTheRequestContinue() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/employees");
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, new MockHttpServletResponse(), chain);

        assertThat(chain.getRequest()).isSameAs(request);
    }

    @Test
    void shouldNotFilter_skipsSwaggerFiles() {
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/swagger-ui/index.html"))).isTrue();
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/v3/api-docs"))).isTrue();
        assertThat(filter.shouldNotFilter(new MockHttpServletRequest("GET", "/employees"))).isFalse();
    }
}
