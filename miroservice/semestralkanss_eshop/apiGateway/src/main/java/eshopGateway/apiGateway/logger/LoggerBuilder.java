package eshopGateway.apiGateway.logger;

/**
 * Builder interface for creating structured log messages.
 */
public interface LoggerBuilder {

    void reset();

    void setDelimiter(String delimiter);

    void setLoggerClass(Class<?> clazz);

    void setRequestURI(String requestURI);

    void setRequestMethod(String requestMethod);

    void setRequestHeaders(String requestHeaders);

    void setResponseStatusCode(String responseStatusCode);

    void trace();

    void debug();

    void info();

    void warn();

    void error();
}