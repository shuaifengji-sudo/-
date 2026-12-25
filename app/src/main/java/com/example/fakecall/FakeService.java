package com.example.fakecall;

import android.content.SharedPreferences;
import android.net.Uri;
import android.telecom.*;

public class FakeService extends ConnectionService {
    @Override
    public Connection onCreateIncomingConnection(PhoneAccountHandle h, ConnectionRequest r) {
        SharedPreferences p = getSharedPreferences("cfg", MODE_PRIVATE);
        Connection c = new Connection() {
            @Override public void onAnswer() { setActive(); }
            @Override public void onAnswer(int videoState) { setActive(); }
            @Override public void onReject() { end(this, DisconnectCause.REJECTED); }
            @Override public void onDisconnect() { end(this, DisconnectCause.LOCAL); }
            @Override public void onAbort() { end(this, DisconnectCause.CANCELED); }
        };
        c.setAddress(Uri.fromParts("tel", p.getString("number", ""), null),
                TelecomManager.PRESENTATION_ALLOWED);
        c.setCallerDisplayName(p.getString("name", ""), TelecomManager.PRESENTATION_ALLOWED);
        c.setRinging();
        return c;
    }

    private static void end(Connection c, int cause) {
        c.setDisconnected(new DisconnectCause(cause));
        c.destroy();
    }
}
