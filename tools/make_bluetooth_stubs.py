"""Writes compile-only JSR-82 Bluetooth and GCF connection stubs."""
import os

OUT = os.path.join('build', 'stubsrc')
files = {}

def add(pkg, name, body):
    files[(pkg, name)] = body

add('javax.microedition.io', 'Connection', '''public interface Connection {
    void close() throws java.io.IOException;
}''')

add('javax.microedition.io', 'StreamConnection', '''public interface StreamConnection extends Connection {
    java.io.DataInputStream openDataInputStream() throws java.io.IOException;
    java.io.DataOutputStream openDataOutputStream() throws java.io.IOException;
}''')

add('javax.microedition.io', 'StreamConnectionNotifier', '''public interface StreamConnectionNotifier extends Connection {
    StreamConnection acceptAndOpen() throws java.io.IOException;
}''')

add('javax.microedition.io', 'Connector', '''public final class Connector {
    public static Connection open(String name) throws java.io.IOException { return null; }
}''')

add('javax.bluetooth', 'DeviceClass', 'public class DeviceClass {}')

add('javax.bluetooth', 'RemoteDevice', '''public class RemoteDevice {
    public String getBluetoothAddress() { return ""; }
    public String getFriendlyName(boolean alwaysAsk) throws java.io.IOException { return ""; }
}''')

add('javax.bluetooth', 'UUID', '''public class UUID {
    public UUID(String value, boolean shortUUID) {}
}''')

add('javax.bluetooth', 'ServiceRecord', '''public interface ServiceRecord {
    int NOAUTHENTICATE_NOENCRYPT = 0;
    String getConnectionURL(int security, boolean master);
}''')

add('javax.bluetooth', 'DiscoveryListener', '''public interface DiscoveryListener {
    int INQUIRY_COMPLETED = 0;
    int INQUIRY_TERMINATED = 5;
    int INQUIRY_ERROR = 7;
    int SERVICE_SEARCH_COMPLETED = 1;
    void deviceDiscovered(RemoteDevice device, DeviceClass cod);
    void inquiryCompleted(int discType, DiscoveryListener listener);
    void servicesDiscovered(int transID, ServiceRecord[] records);
    void serviceSearchCompleted(int transID, int respCode);
}''')

add('javax.bluetooth', 'DiscoveryAgent', '''public class DiscoveryAgent {
    public static final int GIAC = 0x9E8B33;
    public static final int NOT_DISCOVERABLE = 0;
    public boolean startInquiry(int accessCode, DiscoveryListener listener)
        throws java.io.IOException { return true; }
    public int searchServices(int[] attrSet, UUID[] uuidSet,
        RemoteDevice btDev, DiscoveryListener listener) throws java.io.IOException { return 1; }
    public boolean cancelInquiry(DiscoveryListener listener) { return true; }
}''')

add('javax.bluetooth', 'LocalDevice', '''public class LocalDevice {
    public static LocalDevice getLocalDevice() throws java.io.IOException { return null; }
    public DiscoveryAgent getDiscoveryAgent() { return null; }
    public boolean setDiscoverable(int mode) throws java.io.IOException { return true; }
}''')

for (pkg, name), body in files.items():
    directory = os.path.join(OUT, *pkg.split('.'))
    os.makedirs(directory, exist_ok=True)
    with open(os.path.join(directory, name + '.java'), 'w') as f:
        f.write('package %s;\\n%s\\n' % (pkg, body))

print('wrote %d Bluetooth/GCF stub classes' % len(files))
