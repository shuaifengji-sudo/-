package com.example.fakecall;

import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.telecom.*;
import android.text.InputType;
import android.widget.*;

public class MainActivity extends Activity {
    private LinearLayout root;

    static PhoneAccountHandle handle(Context c) {
        return new PhoneAccountHandle(new ComponentName(c, FakeService.class), "fake");
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);
        root.setFitsSystemWindows(true);

        register();
        SharedPreferences p = getSharedPreferences("cfg", MODE_PRIVATE);
        EditText name = field("来电姓名", p.getString("name", "张伟"), InputType.TYPE_CLASS_TEXT);
        EditText number = field("来电号码", p.getString("number", "13800000000"), InputType.TYPE_CLASS_PHONE);
        EditText delay = field("延迟秒数", p.getString("delay", "10"), InputType.TYPE_CLASS_NUMBER);

        button("1. 启用通话账户（只需一次）", () ->
                startActivity(new Intent(TelecomManager.ACTION_CHANGE_PHONE_ACCOUNTS)));

        button("2. 发起假来电", () -> {
            String num = number.getText().toString().trim();
            if (num.isEmpty()) { toast("请填写号码"); return; }
            int sec;
            try { sec = Integer.parseInt(delay.getText().toString()); }
            catch (NumberFormatException e) { sec = 0; }
            p.edit().putString("name", name.getText().toString())
                    .putString("number", num)
                    .putString("delay", String.valueOf(sec)).apply();
            try {
                long at = System.currentTimeMillis() + sec * 1000L;
                PendingIntent pi = PendingIntent.getBroadcast(this, 0,
                        new Intent(this, CallReceiver.class),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                PendingIntent show = PendingIntent.getActivity(this, 0,
                        new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
                getSystemService(AlarmManager.class)
                        .setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), pi);
                toast(sec + " 秒后来电");
            } catch (SecurityException e) {
                toast("请在应用设置中允许闹钟权限");
            }
        });
        setContentView(root);
    }

    private void register() {
        try {
            getSystemService(TelecomManager.class).registerPhoneAccount(
                    PhoneAccount.builder(handle(this), "假来电")
                            .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER)
                            .addSupportedUriScheme(PhoneAccount.SCHEME_TEL)
                            .build());
        } catch (Exception e) {
            toast("注册失败: " + e.getMessage());
        }
    }

    private EditText field(String label, String value, int type) {
        TextView t = new TextView(this);
        t.setText(label);
        root.addView(t);
        EditText e = new EditText(this);
        e.setInputType(type);
        e.setText(value);
        root.addView(e);
        return e;
    }

    private void button(String label, Runnable r) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setOnClickListener(v -> r.run());
        root.addView(btn);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}
