package com.governlogic.smartouch;

import android.os.Bundle;
import android.view.WindowManager;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(StPrinterPlugin.class);
        super.onCreate(savedInstanceState);
        // keep the screen on (TV menu boards, kitchen tablets)
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
}
