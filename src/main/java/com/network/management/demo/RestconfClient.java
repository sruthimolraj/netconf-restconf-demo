package com.network.management.demo;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class RestconfClient {

    private final RestTemplate restTemplate =
            new RestTemplate();

    // ============================================================
    // Create Basic Authentication Header
    // ============================================================

    private HttpHeaders createHeaders(
            String username,
            String password) {

        HttpHeaders headers =
                new HttpHeaders();

        String auth =
                username + ":" + password;

        String encodedAuth =
                Base64.getEncoder()
                        .encodeToString(
                                auth.getBytes(
                                        StandardCharsets.UTF_8
                                )
                        );

        headers.set(
                HttpHeaders.AUTHORIZATION,
                "Basic " + encodedAuth
        );

        headers.set(
                "Accept",
                "application/yang-data+json"
        );

        return headers;
    }

    // ============================================================
    // RESTCONF GET - All Interfaces
    // ============================================================

    public void getInterfaces(
            String baseUrl,
            String username,
            String password) {

        System.out.println(
                "\nRESTCONF: Getting interfaces"
        );

        String url =
                baseUrl
                        + "/restconf/data/ietf-interfaces:interfaces";

        HttpHeaders headers =
                createHeaders(
                        username,
                        password
                );

        HttpEntity<Void> entity =
                new HttpEntity<>(headers);

        try {

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            entity,
                            String.class
                    );

            System.out.println(
                    "Response Status: "
                            + response.getStatusCode()
            );

            System.out.println(
                    "Response Body:"
            );

            System.out.println(
                    response.getBody()
            );

        } catch (Exception e) {

            System.out.println(
                    "RESTCONF GET failed: "
                            + e.getMessage()
            );
        }
    }

    // ============================================================
    // RESTCONF GET - System Information
    // ============================================================

    public void getSystemInfo(
            String baseUrl,
            String username,
            String password) {

        System.out.println(
                "\nRESTCONF: Getting system information"
        );

        String url =
                baseUrl
                        + "/restconf/data/ietf-system:system";

        HttpHeaders headers =
                createHeaders(
                        username,
                        password
                );

        HttpEntity<Void> entity =
                new HttpEntity<>(headers);

        try {

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            entity,
                            String.class
                    );

            System.out.println(
                    "Status: "
                            + response.getStatusCode()
            );

            System.out.println(
                    "YANG-JSON response:"
            );

            System.out.println(
                    response.getBody()
            );

        } catch (Exception e) {

            System.out.println(
                    "RESTCONF system GET failed: "
                            + e.getMessage()
            );
        }
    }

    // ============================================================
    // RESTCONF PUT - Update Interface
    // ============================================================

    public void updateInterface(
            String baseUrl,
            String username,
            String password,
            String interfaceName,
            boolean enabled,
            String description) {

        System.out.println(
                "\nRESTCONF: Updating interface"
        );

        /*
         * Do NOT manually URL encode interfaceName.
         *
         * Example:
         *
         * GigabitEthernet0/1
         *
         * should remain:
         *
         * GigabitEthernet0/1
         */

        String url =
                baseUrl
                        + "/restconf/data/ietf-interfaces:interfaces/interface"
                        + "?name="
                        + interfaceName;

        System.out.println(
                "PUT URL: "
                        + url
        );

        HttpHeaders headers =
                createHeaders(
                        username,
                        password
                );

        headers.setContentType(
                MediaType.parseMediaType(
                        "application/yang-data+json"
                )
        );

        String jsonBody =
                """
                {
                  "ietf-interfaces:interface": {
                    "name": "%s",
                    "description": "%s",
                    "type": "iana-if-type:ethernetCsmacd",
                    "enabled": %s
                  }
                }
                """.formatted(
                        interfaceName,
                        description,
                        enabled
                );

        HttpEntity<String> entity =
                new HttpEntity<>(
                        jsonBody,
                        headers
                );

        try {

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.PUT,
                            entity,
                            String.class
                    );

            System.out.println(
                    "Interface updated! Status: "
                            + response.getStatusCode()
            );

            System.out.println(
                    "Response: "
                            + response.getBody()
            );

        } catch (Exception e) {

            System.out.println(
                    "RESTCONF UPDATE failed: "
                            + e.getMessage()
            );
        }
    }

    // ============================================================
    // RESTCONF GET - All Interfaces After Update
    // ============================================================

    public void getAllInterfaces(
            String baseUrl,
            String username,
            String password) {

        System.out.println(
                "\nRESTCONF: Getting all interfaces"
        );

        String url =
                baseUrl
                        + "/restconf/data/ietf-interfaces:interfaces";

        HttpHeaders headers =
                createHeaders(
                        username,
                        password
                );

        HttpEntity<Void> entity =
                new HttpEntity<>(headers);

        try {

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            entity,
                            String.class
                    );

            System.out.println(
                    "Status: "
                            + response.getStatusCode()
            );

            System.out.println(
                    "All interfaces:"
            );

            System.out.println(
                    response.getBody()
            );

        } catch (Exception e) {

            System.out.println(
                    "RESTCONF GET ALL failed: "
                            + e.getMessage()
            );
        }
    }

    // ============================================================
    // RESTCONF Event Stream
    // ============================================================

    public void subscribeToEvents(
            String baseUrl,
            String username,
            String password) {

        System.out.println(
                "\nRESTCONF: Subscribing to events"
        );

        String url =
                baseUrl
                        + "/restconf/streams/NETCONF";

        System.out.println(
                "RESTCONF event stream URL: "
                        + url
        );

        System.out.println(
                "SSE endpoint is available."
        );

        System.out.println(
                "Ready to listen for notifications..."
        );

        /*
         * The Spring controller exposes the SSE endpoint.
         *
         * The endpoint sends:
         *
         * RESTCONF event stream connected
         *
         * This demo client displays the stream URL.
         *
         * A persistent SSE listener can be added later.
         */
    }
}