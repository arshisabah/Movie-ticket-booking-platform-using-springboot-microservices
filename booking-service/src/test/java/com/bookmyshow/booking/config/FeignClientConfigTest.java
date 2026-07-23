package com.bookmyshow.booking.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;

class FeignClientConfigTest {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    private final RequestInterceptor interceptor =
            new FeignClientConfig().correlationIdForwardingInterceptor();

    @AfterEach
    void clearContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void forwardsCorrelationId_fromInboundRequest_ontoOutboundFeignCall() {
        MockHttpServletRequest inbound = new MockHttpServletRequest();
        inbound.addHeader(CORRELATION_ID_HEADER, "trace-abc-123");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(inbound));

        RequestTemplate template = new RequestTemplate();
        interceptor.apply(template);

        assertThat(template.headers().get(CORRELATION_ID_HEADER)).contains("trace-abc-123");
    }

    @Test
    void doesNothing_whenInboundRequestHasNoCorrelationId() {
        MockHttpServletRequest inbound = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(inbound));

        RequestTemplate template = new RequestTemplate();
        interceptor.apply(template);

        assertThat(template.headers().get(CORRELATION_ID_HEADER)).isNull();
    }

    @Test
    void doesNotThrow_whenCalledOutsideAnHttpRequestContext() {
        // e.g. a scheduled job or async task invoking a Feign client with
        // no inbound HttpServletRequest to read from.
        RequestContextHolder.resetRequestAttributes();

        RequestTemplate template = new RequestTemplate();
        interceptor.apply(template);

        assertThat(template.headers().get(CORRELATION_ID_HEADER)).isNull();
    }
}
