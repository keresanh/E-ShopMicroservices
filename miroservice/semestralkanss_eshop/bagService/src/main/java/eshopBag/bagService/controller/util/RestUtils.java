package eshopBag.bagService.controller.util;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Utility class for REST controllers.
 * Contains helper methods to build HTTP responses.
 */
public class RestUtils {

    private RestUtils() {}
    /**
     * Build a 201 Created response with a Location header pointing to the new resource.
     *
     * @param newResourceId the ID of the new resource
     * @return ResponseEntity with status 201 and Location header
     */
    public static ResponseEntity<Void> created(int newResourceId) {
        final URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(newResourceId)
                .toUri();
        final HttpHeaders headers = new HttpHeaders();
        headers.setLocation(location);
        return new ResponseEntity<>(headers, HttpStatus.CREATED);
    }
}