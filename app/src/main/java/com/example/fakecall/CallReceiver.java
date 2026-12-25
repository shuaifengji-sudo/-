package com.example.fakecall;

import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.telecom.TelecomManager;
import android.widget.Toast;

public class CallReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        String number = c.getSharedPreferences("cfg", Context.MODE_PRIVATE)
                .getString("number", "13800000000");
        Bundle extras = new Bundle();
        extras.putParcelable(TelecomManager.EXTRA_INCOMING_CALL_ADDRESS,
                Uri.fromParts("tel", number, null));
        try {
            c.getSystemService(TelecomManager.class)
                    .addNewIncomingCall(MainActivity.handle(c), extras);
        } catch (Exception e) {
            Toast.makeText(c, "来电失败，请确认已启用通话账户", Toast.LENGTH_LONG).show();
        }
    }
}
