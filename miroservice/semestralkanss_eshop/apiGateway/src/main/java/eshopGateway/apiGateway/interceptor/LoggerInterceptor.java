package eshopGateway.apiGateway.interceptor;

import eshopGateway.apiGateway.logger.LoggerBuilder;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Global gateway filter for logging requests and responses.
 *
 * This filter is executed for every request that passes through
 * the api gateway. It logs request data before forwarding the request
 * and response status after the request is processed.
 *
 * Logging messages are created using {@link LoggerBuilder}.
 */
@Component
public class LoggerInterceptor implements GlobalFilter {

    private final LoggerBuilder loggerBuilder;

    public LoggerInterceptor(LoggerBuilder loggerBuilder) {
        this.loggerBuilder = loggerBuilder;
    }

    /**
     * Filters every request going through the gateway.
     *
     * First, request URI, method and headers are logged.
     * Then the request is passed to the next filter in the chain.
     * After response is created, response status code is logged.
     *
     * @param exchange current server exchange with request and response
     * @param chain gateway filter chain
     * @return reactive {@code Mono<Void>} mono with filter result
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        loggerBuilder.reset();
        loggerBuilder.setDelimiter("\n");
        loggerBuilder.setLoggerClass(this.getClass());
        loggerBuilder.setRequestURI(exchange.getRequest().getURI().toString());
        loggerBuilder.setRequestMethod(exchange.getRequest().getMethod().name());
        loggerBuilder.setRequestHeaders(exchange.getRequest().getHeaders().toString());
        loggerBuilder.info();

        return chain.filter(exchange)
                .then(Mono.fromRunnable(() -> {
                    loggerBuilder.reset();
                    loggerBuilder.setLoggerClass(this.getClass());

                    if (exchange.getResponse().getStatusCode() != null) {
                        loggerBuilder.setResponseStatusCode(exchange.getResponse().getStatusCode().toString());
                    } else {
                        loggerBuilder.setResponseStatusCode("UNKNOWN");
                    }

                    loggerBuilder.info();
                }));
    }
}