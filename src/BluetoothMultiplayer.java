import java.io.*;
import javax.bluetooth.*;
import javax.microedition.io.*;

/**
 * Two-device Bluetooth link for RallyCity (JSR-82 / RFCOMM).
 * Sends compact player/vehicle snapshots at about 20 Hz.
 * Network I/O is isolated from the game/render thread.
 */
public class BluetoothMultiplayer implements Runnable, DiscoveryListener {
    public static final int OFF = 0;
    public static final int HOST = 1;
    public static final int VISITOR = 2;

    public static final int IDLE = 0;
    public static final int SEARCHING = 1;
    public static final int WAITING = 2;
    public static final int CONNECTED = 3;
    public static final int DISCONNECTED = 4;
    public static final int ERROR = 5;

    private static final String SERVICE_UUID =
        "7D2A4F1C8B6E4A3D9C0B5E7F12345678";
    private static final int PACKET_SIZE = 22;

    private int role;
    private volatile int state = IDLE;
    private volatile boolean running;
    private Thread worker;
    private DiscoveryAgent agent;
    private volatile StreamConnectionNotifier notifier;
    private volatile StreamConnection connection;
    private String serviceUrl;
    private boolean inquiryFinished;

    private volatile float localX, localZ, localHeading, localSpeed;
    private volatile boolean localVehicle = true;

    private volatile float remoteX, remoteZ, remoteHeading, remoteSpeed;
    private volatile boolean remoteVehicle = true;
    private volatile boolean remoteReady;
    private volatile int remoteSequence = -1;

    public synchronized void startHost() {
        start(HOST);
    }

    public synchronized void startVisitor() {
        start(VISITOR);
    }

    private void start(int r) {
        close();
        role = r;
        running = true;
        state = r == HOST ? WAITING : SEARCHING;
        worker = new Thread(this);
        worker.start();
    }

    public synchronized void setLocalState(float x, float z,
            float heading, float speed, boolean inVehicle) {
        localX = x;
        localZ = z;
        localHeading = heading;
        localSpeed = speed;
        localVehicle = inVehicle;
    }

    public void run() {
        try {
            LocalDevice local = LocalDevice.getLocalDevice();
            agent = local.getDiscoveryAgent();

            if (role == HOST) {
                local.setDiscoverable(DiscoveryAgent.GIAC);
                notifier = (StreamConnectionNotifier)Connector.open(
                    "btspp://localhost:" + SERVICE_UUID +
                    ";name=RallyCity;authenticate=false;encrypt=false");
                if (!running) return;
                state = WAITING;
                connection = notifier.acceptAndOpen();
            } else {
                findHost();
                if (!running) return;
                connection = (StreamConnection)Connector.open(serviceUrl);
            }

            if (!running || connection == null) return;

            DataInputStream in = connection.openDataInputStream();
            DataOutputStream out = connection.openDataOutputStream();
            state = CONNECTED;
            int sequence = 0;

            while (running) {
                out.writeInt(sequence++);
                out.writeFloat(localX);
                out.writeFloat(localZ);
                out.writeFloat(localHeading);
                out.writeBoolean(localVehicle);
                out.writeFloat(localSpeed);
                out.writeByte(0);
                out.flush();

                while (in.available() >= PACKET_SIZE) {
                    int seq = in.readInt();
                    float x = in.readFloat();
                    float z = in.readFloat();
                    float h = in.readFloat();
                    boolean vehicle = in.readBoolean();
                    float speed = in.readFloat();
                    in.readByte();

                    if (seq != remoteSequence) {
                        remoteSequence = seq;
                        remoteX = x;
                        remoteZ = z;
                        remoteHeading = h;
                        remoteVehicle = vehicle;
                        remoteSpeed = speed;
                        remoteReady = true;
                    }
                }

                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    if (!running) break;
                }
            }

            try { in.close(); } catch (Exception e) {}
            try { out.close(); } catch (Exception e) {}
        } catch (Exception e) {
            if (running) state = ERROR;
        } finally {
            closeConnection();
            if (running && state == CONNECTED) state = DISCONNECTED;
        }
    }

    private void findHost() throws Exception {
        synchronized (this) {
            serviceUrl = null;
            inquiryFinished = false;
            state = SEARCHING;
            agent.startInquiry(DiscoveryAgent.GIAC, this);

            long end = System.currentTimeMillis() + 25000L;
            while (running && serviceUrl == null &&
                   System.currentTimeMillis() < end) {
                wait(500);
                if (inquiryFinished && serviceUrl == null) {
                    // Service searches can finish just after inquiry.
                    wait(500);
                }
            }
        }

        if (serviceUrl == null) {
            throw new IOException("No RallyCity host found");
        }
    }

    public void deviceDiscovered(RemoteDevice device, DeviceClass type) {
        if (!running || agent == null) return;
        try {
            UUID[] uuids = new UUID[] {
                new UUID(SERVICE_UUID, false)
            };
            agent.searchServices(null, uuids, device, this);
        } catch (Exception e) {
        }
    }

    public void inquiryCompleted(int code, DiscoveryListener listener) {
        synchronized (this) {
            inquiryFinished = true;
            notifyAll();
        }
    }

    public void servicesDiscovered(int transaction,
                                   ServiceRecord[] records) {
        if (records == null) return;
        synchronized (this) {
            if (serviceUrl != null) return;
            for (int i = 0; i < records.length; i++) {
                String url = records[i].getConnectionURL(
                    ServiceRecord.NOAUTHENTICATE_NOENCRYPT, false);
                if (url != null) {
                    serviceUrl = url;
                    notifyAll();
                    return;
                }
            }
        }
    }

    public void serviceSearchCompleted(int transaction, int code) {
        synchronized (this) {
            notifyAll();
        }
    }

    public int getState() {
        return state;
    }

    public boolean isConnected() {
        return state == CONNECTED;
    }

    public boolean hasRemotePlayer() {
        return remoteReady && state == CONNECTED;
    }

    public float getRemoteX() { return remoteX; }
    public float getRemoteZ() { return remoteZ; }
    public float getRemoteHeading() { return remoteHeading; }
    public float getRemoteSpeed() { return remoteSpeed; }
    public boolean isRemoteInVehicle() { return remoteVehicle; }

    public String getStatusText() {
        if (state == SEARCHING) return "BT: SEARCHING";
        if (state == WAITING) return "BT: WAITING FOR PLAYER";
        if (state == CONNECTED) return "BT: CONNECTED";
        if (state == ERROR) return "BT: CONNECTION ERROR";
        if (state == DISCONNECTED) return "BT: DISCONNECTED";
        return "BT: OFF";
    }

    public synchronized void close() {
        running = false;
        if (agent != null) {
            try { agent.cancelInquiry(this); } catch (Exception e) {}
        }
        closeConnection();
        if (worker != null) worker.interrupt();
        worker = null;
        remoteReady = false;
        remoteSequence = -1;
        if (state != IDLE) state = DISCONNECTED;
    }

    private synchronized void closeConnection() {
        try {
            if (connection != null) connection.close();
        } catch (Exception e) {}
        connection = null;

        try {
            if (notifier != null) notifier.close();
        } catch (Exception e) {}
        notifier = null;
    }
}
