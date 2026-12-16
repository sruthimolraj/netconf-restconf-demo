package com.network.management.demo;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DemoRunner {

    private final NetconfClient netconfClient;
    private final RestconfClient restconfClient;

    @EventListener(ApplicationReadyEvent.class)
    public void runDemo() throws Exception {

        System.out.println("\n========================================");
        System.out.println("   NETCONF + RESTCONF DEMO");
        System.out.println("========================================\n");

        // =====================================================
        // NETCONF
        // =====================================================

        System.out.println("===== NETCONF =====");

        String netconfHost = "localhost";
        int netconfPort = 830;
        String netconfUser = "netconf";
        String netconfPass = "netconf";

        try {

            netconfClient.connect(
                    netconfHost,
                    netconfPort,
                    netconfUser,
                    netconfPass
            );

            System.out.println("\n--- NETCONF GET ---");

            netconfClient.getSystemName(
                    netconfHost,
                    netconfPort,
                    netconfUser,
                    netconfPass
            );

            System.out.println("\n--- NETCONF SET ---");

            netconfClient.setInterfaceStatus(
                    netconfHost,
                    netconfPort,
                    netconfUser,
                    netconfPass,
                    "GigabitEthernet0/1",
                    true
            );

            System.out.println("\n--- NETCONF WALK ---");

            netconfClient.walkInterfaces(
                    netconfHost,
                    netconfPort,
                    netconfUser,
                    netconfPass
            );

            System.out.println("\n--- NETCONF NOTIFICATION ---");

            netconfClient.subscribeToNotifications(
                    netconfHost,
                    netconfPort,
                    netconfUser,
                    netconfPass
            );

        } catch (Exception e) {

            System.out.println(
                    "NETCONF failed: "
                    + e.getMessage()
            );
        }

        // =====================================================
        // RESTCONF
        // =====================================================

        System.out.println("\n===== RESTCONF =====");

        String restconfUrl = "http://localhost:8080";

        String restconfUser = "netconf";
        String restconfPass = "netconf";

        try {

            System.out.println("\n--- RESTCONF GET ---");

            restconfClient.getInterfaces(
                    restconfUrl,
                    restconfUser,
                    restconfPass
            );

            System.out.println("\n--- RESTCONF SYSTEM INFO ---");

            restconfClient.getSystemInfo(
                    restconfUrl,
                    restconfUser,
                    restconfPass
            );

            System.out.println("\n--- RESTCONF UPDATE ---");

            restconfClient.updateInterface(
                    restconfUrl,
                    restconfUser,
                    restconfPass,
                    "GigabitEthernet0/1",
                    true,
                    "Updated by NETCONF RESTCONF demo"
            );

            System.out.println("\n--- RESTCONF GET ALL ---");

            restconfClient.getAllInterfaces(
                    restconfUrl,
                    restconfUser,
                    restconfPass
            );

            System.out.println("\n--- RESTCONF EVENTS ---");

            restconfClient.subscribeToEvents(
                    restconfUrl,
                    restconfUser,
                    restconfPass
            );

        } catch (Exception e) {

            System.out.println(
                    "RESTCONF failed: "
                    + e.getMessage()
            );
        }

        System.out.println("\n========================================");
        System.out.println("          DEMO COMPLETE");
        System.out.println("========================================");
    }
}