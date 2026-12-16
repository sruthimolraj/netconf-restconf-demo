package com.network.management.demo;

import org.springframework.stereotype.Component;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.session.ClientSession;
import org.apache.sshd.client.channel.ClientChannel;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
public class NetconfClient {

    private static final String NETCONF_END = "]]>]]>";

    private SshClient client;
    private ClientSession session;
    private ClientChannel channel;

    private OutputStream out;
    private InputStream in;

    // =========================================================
    // CONNECT
    // =========================================================

    public void connect(
            String host,
            int port,
            String username,
            String password) throws Exception {

        System.out.println(
                "Connecting to NETCONF server at "
                        + host + ":" + port
        );

        client = SshClient.setUpDefaultClient();
        client.start();

        session = client.connect(username, host, port)
                .verify(10, TimeUnit.SECONDS)
                .getSession();

        session.addPasswordIdentity(password);

        session.auth()
                .verify(10, TimeUnit.SECONDS);

        System.out.println(
                "SSH connection established"
        );

        channel = session.createSubsystemChannel("netconf");

        channel.open()
                .verify(10, TimeUnit.SECONDS);

        System.out.println(
                "NETCONF subsystem opened"
        );

        out = channel.getInvertedIn();
        in = channel.getInvertedOut();

        sendHello();

        System.out.println(
                "Sent HELLO message"
        );

        System.out.println(
                "Waiting for server HELLO..."
        );

        String serverHello =
                readNetconfMessage();

        System.out.println(
                "Server HELLO response:"
        );

        System.out.println(
                serverHello
        );

        System.out.println(
                "NETCONF connection ready"
        );
    }

    // =========================================================
    // HELLO
    // =========================================================

    private void sendHello() throws Exception {

        String hello =
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<hello xmlns=\"urn:ietf:params:xml:ns:netconf:base:1.0\">" +
                "<capabilities>" +
                "<capability>" +
                "urn:ietf:params:netconf:base:1.0" +
                "</capability>" +
                "</capabilities>" +
                "</hello>" +
                NETCONF_END;

        out.write(
                hello.getBytes(
                        StandardCharsets.UTF_8
                )
        );

        out.flush();
    }

    // =========================================================
    // READ NETCONF BASE:1.0 MESSAGE
    // =========================================================

    private String readNetconfMessage()
            throws Exception {

        StringBuilder response =
                new StringBuilder();

        int previous1 = -1;
        int previous2 = -1;

        int current;

        while ((current = in.read()) != -1) {

            response.append(
                    (char) current
            );

            if (previous2 == ']' &&
                    previous1 == ']' &&
                    current == '>') {

                if (response
                        .toString()
                        .endsWith(NETCONF_END)) {

                    return response.toString();
                }
            }

            previous2 = previous1;
            previous1 = current;
        }

        return response.toString();
    }

    // =========================================================
    // OPEN CONNECTION
    // =========================================================

    private void openConnection(
            String host,
            int port,
            String username,
            String password)
            throws Exception {

        connect(
                host,
                port,
                username,
                password
        );
    }

    // =========================================================
    // NETCONF GET
    // Gets NETCONF server monitoring information
    // =========================================================

    public void getSystemName(
            String host,
            int port,
            String username,
            String password) {

        try {

            System.out.println(
                    "NETCONF GET: Getting NETCONF server information"
            );

            openConnection(
                    host,
                    port,
                    username,
                    password
            );

            String rpc =
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +

                    "<rpc message-id=\"101\" " +
                    "xmlns=\"urn:ietf:params:xml:ns:netconf:base:1.0\">" +

                    "<get>" +

                    "<filter type=\"subtree\">" +

                    "<netconf-state " +
                    "xmlns=\"urn:ietf:params:xml:ns:yang:ietf-netconf-monitoring\">" +

                    "<capabilities/>" +

                    "</netconf-state>" +

                    "</filter>" +

                    "</get>" +

                    "</rpc>" +

                    NETCONF_END;

            out.write(
                    rpc.getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            out.flush();

            System.out.println(
                    "Sent GET RPC for NETCONF monitoring information"
            );

            String response =
                    readNetconfMessage();

            System.out.println(
                    "NETCONF GET Response:"
            );

            System.out.println(
                    response
            );

        } catch (Exception e) {

            System.out.println(
                    "NETCONF GET Error: "
                            + e.getMessage()
            );

        } finally {

            close();
        }
    }

    // =========================================================
    // NETCONF SET
    //
    // Demonstrates a NETCONF configuration update
    // using NACM write-default.
    // =========================================================

    public void setInterfaceStatus(
            String host,
            int port,
            String username,
            String password,
            String interfaceName,
            boolean enabled) {

        try {

            System.out.println(
                    "NETCONF SET: Demonstrating configuration update"
            );

            openConnection(
                    host,
                    port,
                    username,
                    password
            );

            String writeDefault =
                    enabled
                            ? "permit"
                            : "deny";

            String rpc =
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +

                    "<rpc message-id=\"102\" " +
                    "xmlns=\"urn:ietf:params:xml:ns:netconf:base:1.0\">" +

                    "<edit-config>" +

                    "<target>" +
                    "<running/>" +
                    "</target>" +

                    "<config>" +

                    "<nacm " +
                    "xmlns=\"urn:ietf:params:xml:ns:yang:ietf-netconf-acm\">" +

                    "<write-default>" +
                    writeDefault +
                    "</write-default>" +

                    "</nacm>" +

                    "</config>" +

                    "</edit-config>" +

                    "</rpc>" +

                    NETCONF_END;

            out.write(
                    rpc.getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            out.flush();

            System.out.println(
                    "Sent edit-config RPC"
            );

            String response =
                    readNetconfMessage();

            System.out.println(
                    "Edit-config Response:"
            );

            System.out.println(
                    response
            );

        } catch (Exception e) {

            System.out.println(
                    "NETCONF SET Error: "
                            + e.getMessage()
            );

        } finally {

            close();
        }
    }

    // =========================================================
    // NETCONF WALK
    // Gets NETCONF monitoring information
    // =========================================================

    public void walkInterfaces(
            String host,
            int port,
            String username,
            String password) {

        try {

            System.out.println(
                    "NETCONF WALK: Getting NETCONF server data"
            );

            openConnection(
                    host,
                    port,
                    username,
                    password
            );

            String rpc =
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +

                    "<rpc message-id=\"104\" " +
                    "xmlns=\"urn:ietf:params:xml:ns:netconf:base:1.0\">" +

                    "<get>" +

                    "<filter type=\"subtree\">" +

                    "<netconf-state " +
                    "xmlns=\"urn:ietf:params:xml:ns:yang:ietf-netconf-monitoring\"/>" +

                    "</filter>" +

                    "</get>" +

                    "</rpc>" +

                    NETCONF_END;

            out.write(
                    rpc.getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            out.flush();

            System.out.println(
                    "Sent GET RPC for NETCONF server data"
            );

            String response =
                    readNetconfMessage();

            System.out.println(
                    "NETCONF WALK Response:"
            );

            System.out.println(
                    response
            );

        } catch (Exception e) {

            System.out.println(
                    "NETCONF WALK Error: "
                            + e.getMessage()
            );

        } finally {

            close();
        }
    }

    // =========================================================
    // NOTIFICATIONS
    // =========================================================

    public void subscribeToNotifications(
            String host,
            int port,
            String username,
            String password) {

        try {

            System.out.println(
                    "NETCONF: Subscribing to notifications"
            );

            openConnection(
                    host,
                    port,
                    username,
                    password
            );

            String rpc =
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +

                    "<rpc message-id=\"105\" " +
                    "xmlns=\"urn:ietf:params:xml:ns:netconf:base:1.0\">" +

                    "<create-subscription " +
                    "xmlns=\"urn:ietf:params:xml:ns:netconf:notification:1.0\">" +

                    "</create-subscription>" +

                    "</rpc>" +

                    NETCONF_END;

            out.write(
                    rpc.getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            out.flush();

            System.out.println(
                    "Subscription request sent."
            );

            String response =
                    readNetconfMessage();

            System.out.println(
                    "Subscription Response:"
            );

            System.out.println(
                    response
            );

        } catch (Exception e) {

            System.out.println(
                    "NETCONF Notification Error: "
                            + e.getMessage()
            );

        } finally {

            close();
        }
    }

    // =========================================================
    // CLOSE
    // =========================================================

    public void close() {

        try {

            if (channel != null) {

                channel.close();
                channel = null;
            }

            if (session != null) {

                session.close();
                session = null;
            }

            if (client != null) {

                client.stop();
                client = null;
            }

        } catch (Exception e) {

            System.out.println(
                    "Error while closing NETCONF connection: "
                            + e.getMessage()
            );
        }
    }
}