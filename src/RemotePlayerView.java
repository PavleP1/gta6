import javax.microedition.m3g.*;

/** Reusable scene objects for the other Bluetooth player. */
public class RemotePlayerView {
    private Mesh remoteCar;
    private PlayerCharacter remotePlayer;

    public RemotePlayerView(Group scene) {
        remoteCar = Car.buildMesh(0xD05040, false);
        remoteCar.setRenderingEnable(false);
        scene.addChild(remoteCar);

        remotePlayer = new PlayerCharacter(scene);
        remotePlayer.setVisible(false);
    }

    public void update(BluetoothMultiplayer link) {
        if (link == null || !link.hasRemotePlayer()) {
            remoteCar.setRenderingEnable(false);
            remotePlayer.setVisible(false);
            return;
        }

        if (link.isRemoteInVehicle()) {
            remotePlayer.setVisible(false);
            remoteCar.setRenderingEnable(true);
            Car.put(remoteCar, link.getRemoteX(),
                    link.getRemoteZ(), link.getRemoteHeading());
        } else {
            remoteCar.setRenderingEnable(false);
            remotePlayer.place(link.getRemoteX(),
                    link.getRemoteZ(), link.getRemoteHeading());
            remotePlayer.setVisible(true);
        }
    }
}
