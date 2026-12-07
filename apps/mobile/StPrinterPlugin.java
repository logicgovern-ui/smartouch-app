package com.governlogic.smartouch;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.os.Build;
import android.util.Base64;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import java.io.OutputStream;
import java.util.UUID;

/** Prints ESC/POS bytes to a paired Bluetooth (classic, SPP) receipt printer. */
@CapacitorPlugin(name = "StPrinter", permissions = { @Permission(alias = "bt", strings = { Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN }) })
public class StPrinterPlugin extends Plugin {
    private static final UUID SPP = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private boolean needPerm() { return Build.VERSION.SDK_INT >= 31 && getPermissionState("bt") != PermissionState.GRANTED; }

    @PluginMethod
    public void list(PluginCall call) { if (needPerm()) { requestPermissionForAlias("bt", call, "permCb"); return; } doList(call); }

    @PluginMethod
    public void print(PluginCall call) { if (needPerm()) { requestPermissionForAlias("bt", call, "permCb"); return; } doPrint(call); }

    @PermissionCallback
    private void permCb(PluginCall call) {
        if (getPermissionState("bt") != PermissionState.GRANTED) { call.reject("Allow Nearby devices / Bluetooth for Smartouch"); return; }
        if ("print".equals(call.getMethodName())) doPrint(call); else doList(call);
    }

    private void doList(PluginCall call) {
        try {
            BluetoothAdapter a = BluetoothAdapter.getDefaultAdapter();
            if (a == null) { call.reject("This device has no Bluetooth"); return; }
            if (!a.isEnabled()) { call.reject("Turn on Bluetooth first"); return; }
            JSArray arr = new JSArray();
            for (BluetoothDevice d : a.getBondedDevices()) { JSObject o = new JSObject(); o.put("name", d.getName()); o.put("address", d.getAddress()); arr.put(o); }
            JSObject r = new JSObject(); r.put("devices", arr); call.resolve(r);
        } catch (SecurityException e) { call.reject("Allow Nearby devices / Bluetooth for Smartouch"); }
    }

    private void doPrint(final PluginCall call) {
        final String addr = call.getString("address"), data = call.getString("data");
        if (addr == null || data == null) { call.reject("Choose a printer first"); return; }
        new Thread(() -> {
            BluetoothSocket s = null;
            try {
                BluetoothAdapter a = BluetoothAdapter.getDefaultAdapter();
                try { a.cancelDiscovery(); } catch (SecurityException ignored) { }
                BluetoothDevice d = a.getRemoteDevice(addr);
                try { s = d.createRfcommSocketToServiceRecord(SPP); s.connect(); }
                catch (Exception first) { try { if (s != null) s.close(); } catch (Exception ignored) { } s = d.createInsecureRfcommSocketToServiceRecord(SPP); s.connect(); }
                OutputStream os = s.getOutputStream();
                os.write(Base64.decode(data, Base64.DEFAULT));
                os.flush();
                Thread.sleep(500);
                call.resolve();
            } catch (Exception e) {
                call.reject("Could not print: " + e.getMessage());
            } finally {
                try { if (s != null) s.close(); } catch (Exception ignored) { }
            }
        }).start();
    }
}
