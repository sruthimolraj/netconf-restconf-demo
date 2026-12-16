package com.network.management.demo;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/restconf")
public class RestconfController {

    private final Map<String, Map<String, Object>> interfaces =
            new LinkedHashMap<>();

    public RestconfController() {

        Map<String, Object> eth0 =
                new LinkedHashMap<>();

        eth0.put(
                "name",
                "GigabitEthernet0/1"
        );

        eth0.put(
                "description",
                "Main Ethernet Interface"
        );

        eth0.put(
                "type",
                "iana-if-type:ethernetCsmacd"
        );

        eth0.put(
                "enabled",
                true
        );

        Map<String, Object> loopback =
                new LinkedHashMap<>();

        loopback.put(
                "name",
                "Loopback0"
        );

        loopback.put(
                "description",
                "Loopback Interface"
        );

        loopback.put(
                "type",
                "iana-if-type:softwareLoopback"
        );

        loopback.put(
                "enabled",
                true
        );

        interfaces.put(
                "GigabitEthernet0/1",
                eth0
        );

        interfaces.put(
                "Loopback0",
                loopback
        );
    }

    // ============================================================
    // RESTCONF GET - System Information
    // ============================================================

    @GetMapping(
            value = "/data/ietf-system:system",
            produces = "application/yang-data+json"
    )
    public ResponseEntity<Map<String, Object>> getSystem() {

        Map<String, Object> system =
                new LinkedHashMap<>();

        system.put(
                "hostname",
                "localhost-netconf-device"
        );

        system.put(
                "contact",
                "NETCONF RESTCONF Demo"
        );

        system.put(
                "location",
                "Local NETCONF/RESTCONF Demo"
        );

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "ietf-system:system",
                system
        );

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // RESTCONF GET - All Interfaces
    // ============================================================

    @GetMapping(
            value = "/data/ietf-interfaces:interfaces",
            produces = "application/yang-data+json"
    )
    public ResponseEntity<Map<String, Object>> getInterfaces() {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "ietf-interfaces:interfaces",
                Map.of(
                        "interface",
                        interfaces.values()
                )
        );

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // RESTCONF POST - Create Interface
    // ============================================================

    @PostMapping(
            value = "/data/ietf-interfaces:interfaces",
            consumes = "application/yang-data+json",
            produces = "application/yang-data+json"
    )
    public ResponseEntity<Map<String, Object>> createInterface(
            @RequestBody Map<String, Object> body) {

        Object interfaceObject =
                body.get(
                        "ietf-interfaces:interface"
                );

        if (interfaceObject instanceof Map<?, ?> interfaceData) {

            String name =
                    String.valueOf(
                            interfaceData.get("name")
                    );

            Map<String, Object> newInterface =
                    new LinkedHashMap<>();

            for (
                    Map.Entry<?, ?> entry :
                    interfaceData.entrySet()
            ) {

                newInterface.put(
                        String.valueOf(
                                entry.getKey()
                        ),
                        entry.getValue()
                );
            }

            interfaces.put(
                    name,
                    newInterface
            );

            return ResponseEntity.ok(body);
        }

        return ResponseEntity.badRequest().build();
    }

    // ============================================================
    // RESTCONF PUT - Update Interface
    // ============================================================

    @PutMapping(
            value = "/data/ietf-interfaces:interfaces/interface",
            consumes = "application/yang-data+json",
            produces = "application/yang-data+json"
    )
    public ResponseEntity<Map<String, Object>> updateInterface(
            @RequestParam String name,
            @RequestBody Map<String, Object> body) {

        Object interfaceObject =
                body.get(
                        "ietf-interfaces:interface"
                );

        if (interfaceObject instanceof Map<?, ?> interfaceData) {

            Map<String, Object> updated =
                    new LinkedHashMap<>();

            for (
                    Map.Entry<?, ?> entry :
                    interfaceData.entrySet()
            ) {

                updated.put(
                        String.valueOf(
                                entry.getKey()
                        ),
                        entry.getValue()
                );
            }

            updated.put(
                    "name",
                    name
            );

            interfaces.put(
                    name,
                    updated
            );

            return ResponseEntity.ok(body);
        }

        return ResponseEntity.badRequest().build();
    }

    // ============================================================
    // RESTCONF Event Stream
    // ============================================================

    @GetMapping(
            value = "/streams/NETCONF",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public org.springframework.web.servlet.mvc.method.annotation.SseEmitter eventStream() {

        var emitter =
                new org.springframework.web.servlet.mvc.method.annotation.SseEmitter(
                        300000L
                );

        try {

            emitter.send(
                    org.springframework.web.servlet.mvc.method.annotation.SseEmitter
                            .event()
                            .name("NETCONF")
                            .data(
                                    "RESTCONF event stream connected"
                            )
            );

        } catch (Exception e) {

            emitter.completeWithError(e);
        }

        return emitter;
    }
}