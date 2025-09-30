// RingNode.java
import java.io.*;
import java.net.*;

public class RingNode {
    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: java RingNode <listenPort> <nextHost> <nextPort> [startMessage]");
            System.exit(1);
        }
        int listenPort = Integer.parseInt(args[0]);
        String nextHost = args[1];
        int nextPort = Integer.parseInt(args[2]);
        String startMessage = args.length >= 4 ? args[3] : null;

        // 1) Start server to accept from predecessor
        ServerSocket server = new ServerSocket(listenPort);
        System.out.println("Listening on " + listenPort);

        // 2) Repeatedly try connecting to successor
        Socket toNext = null;
        while (toNext == null) {
            try {
                toNext = new Socket(nextHost, nextPort);
            } catch (IOException e) {
                Thread.sleep(300); // wait and retry
            }
        }
        System.out.println("Connected to successor " + nextHost + ":" + nextPort);

        // 3) Accept predecessor
        // ...existing code...
        Socket fromPrev = server.accept();
        InetSocketAddress remote = (InetSocketAddress) fromPrev.getRemoteSocketAddress();
        System.out.println("Accepted predecessor remote=" + remote.getAddress().getHostAddress() + ":" + remote.getPort()
                + " -> local=" + fromPrev.getLocalAddress().getHostAddress() + ":" + fromPrev.getLocalPort());
        // ...existing code...

        BufferedReader in = new BufferedReader(new InputStreamReader(fromPrev.getInputStream()));
        PrintWriter out = new PrintWriter(new OutputStreamWriter(toNext.getOutputStream()), true);

        // If this node starts the ring, send the first message
        if (startMessage != null) {
            String msg = "[start@" + listenPort + "] " + startMessage;
            System.out.println("Sending: " + msg);
            out.println(msg);
        }

        // Forward loop: read one line, print, forward, stop on END
        // Forward loop: read one line, print, forward, stop on END
        String line;
        BufferedReader stdin = new BufferedReader(new InputStreamReader(System.in));
        while ((line = in.readLine()) != null) {
            System.out.println("Received: " + line);

            // If the incoming line itself is END, pass it along and stop.
            if ("END".equals(line)) {
                out.println("END");
                break;
            }

            // Prepare the normal forwarded payload.
            String forwarded = line + " -> " + listenPort;
            System.out.println("Forwarding: " + forwarded);
            System.out.print("[Enter=forward, type END to stop] ");

            // Read one console line and decide what to do.
            String cmd = stdin.readLine();                 

            if (cmd != null && cmd.trim().equalsIgnoreCase("END")) {
                out.println("END");                        // inject terminator
                break;                                     // exit this node
            } else {
                out.println(forwarded);                    // normal forward
            }
        }


        // Cleanup
        try { in.close(); } catch (Exception ignored) {}
        try { out.close(); } catch (Exception ignored) {}
        try { fromPrev.close(); } catch (Exception ignored) {}
        try { toNext.close(); } catch (Exception ignored) {}
        try { server.close(); } catch (Exception ignored) {}
        System.out.println("Node " + listenPort + " terminated.");
    }
}
