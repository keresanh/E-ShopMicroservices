package eshopGateway.apiGateway.logger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of  {@link LoggerBuilder} logger builder.
 *
 * This class collects different parts of a log message and then
 * writes the final message with selected log level.
 */
@Service
public class LoggerBuilderImpl implements LoggerBuilder {

    private String delimiter;
    private final List<String> logMessageParts;
    private Logger logger;

    public LoggerBuilderImpl() {
        this.delimiter = "; ";
        this.logMessageParts = new ArrayList<>();
        this.logger = LoggerFactory.getLogger(LoggerBuilderImpl.class);
    }

    /**
     * Clears all previously added log message parts.
     *
     * This method should be called before building a new log message.
     */
    @Override
    public void reset() {
        this.logMessageParts.clear();
    }

    @Override
    public void setDelimiter(String delimiter) {
        this.delimiter = delimiter;
    }

    @Override
    public void setLoggerClass(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
    }

    @Override
    public void setRequestURI(String requestURI) {
        this.logMessageParts.add("Request URI: " + requestURI);
    }

    @Override
    public void setRequestMethod(String requestMethod) {
        this.logMessageParts.add("Request Method: " + requestMethod);
    }

    @Override
    public void setRequestHeaders(String requestHeaders) {
        this.logMessageParts.add("Request Headers: " + requestHeaders);
    }

    @Override
    public void setResponseStatusCode(String responseStatusCode) {
        this.logMessageParts.add("Response status code: " + responseStatusCode);
    }

    @Override
    public void trace() {
        logger.trace(String.join(delimiter, logMessageParts));
    }

    @Override
    public void debug() {
        logger.debug(String.join(delimiter, logMessageParts));
    }

    @Override
    public void info() {
        logger.info(String.join(delimiter, logMessageParts));
    }

    @Override
    public void warn() {
        logger.warn(String.join(delimiter, logMessageParts));
    }

    @Override
    public void error() {
        logger.error(String.join(delimiter, logMessageParts));
    }
}