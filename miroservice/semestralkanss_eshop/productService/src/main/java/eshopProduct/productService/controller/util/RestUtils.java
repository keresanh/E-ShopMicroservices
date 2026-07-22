package eshopProduct.productService.controller.util;

import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Utility class for REST controllers.
 * Contains helper methods to build HTTP responses.
 */
public class RestUtils {

    /**
     * Creates location header based on the current request uri.
     *
     * @param path additional path to the created resource
     * @param uriVariableValues values used for uri variables
     * @return http headers with location header
     */
    public static HttpHeaders createLocationHeaderFromCurrentUri(String path, Object... uriVariableValues) {
        assert path != null;

        final URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path(path).buildAndExpand(
                uriVariableValues).toUri();
        final HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.LOCATION, location.toASCIIString());
        return headers;
    }
}