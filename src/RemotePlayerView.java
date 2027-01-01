import javax.microedition.m3g.*;

/** Smoothed, reusable scene objects for the other Bluetooth player. */
public class RemotePlayerView {
    private Mesh remoteCar;
    private PlayerCharacter remotePlayer;
    private boolean initialized;
    private float x, z, heading;

    public RemotePlayerView(Group scene) {
        remoteCar = Car.buildMesh(0xD05040, false);
        remoteCar.setRenderingEnable(false);
        scene.addChild(remoteCar);

        remotePlayer = new PlayerCharacter(scene);
        remotePlayer.setVisible(false);
    }

    public void update(BluetoothMultiplayer link, float dt) {
        if (link == null || !link.hasRemotePlayer()) {
            remoteCar.setRenderingEnable(false);
            remotePlayer.setVisible(false);
            initialized = false;
            return;
        }

        float targetHeading = link.getRemoteHeading();
        float targetX = link.getRemoteX() +
                (float)Math.sin(targetHeading) *
                link.getRemoteSpeed() * 0.055f;
        float targetZ = link.getRemoteZ() +
                (float)Math.cos(targetHeading) *
                link.getRemoteSpeed() * 0.055f;

        if (!initialized) {
            x = targetX;
            z = targetZ;
            heading = targetHeading;
            initialized = true;
        } else {
            float blend = Math.min(1f, dt * 13f);
            x += (targetX - x) * blend;
            z += (targetZ - z) * blend;
            heading += Car.norm(targetHeading - heading) * blend;
        }

        if (link.isRemoteInVehicle()) {
            remotePlayer.setVisible(false);
            remoteCar.setRenderingEnable(true);
            Car.put(remoteCar, x, z, heading);
        } else {
            remoteCar.setRenderingEnable(false);
            remotePlayer.place(x, z, heading);
            remotePlayer.setVisible(true);
        }
    }
}
