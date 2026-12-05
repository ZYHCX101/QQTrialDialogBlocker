package com.example.qqtrialdialogblocker;

import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class QQTrialHook implements IXposedHookLoadPackage {
    private static final String TAG = "QQTrialDialogBlocker";
    private static final String TARGET = "com.tencent.mobileqq";
    private static final String PHRASE = "当前体验活动已经结束";
    private static final Map<Dialog, Boolean> seen = Collections.synchronizedMap(new WeakHashMap<Dialog, Boolean>());

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (!TARGET.equals(p.packageName)) return;
        XposedBridge.log(TAG + ": loaded, process=" + p.processName);
        try {
            XposedBridge.hookAllMethods(Dialog.class, "show", new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) {
                    if (!(param.thisObject instanceof Dialog)) return;
                    Dialog d = (Dialog) param.thisObject;
                    if (Boolean.TRUE.equals(seen.get(d))) return;
                    try {
                        View decor = d.getWindow() == null ? null : d.getWindow().getDecorView();
                        StringBuilder b = new StringBuilder();
                        scan(decor, b, 0);
                        if (b.indexOf(PHRASE) >= 0) {
                            seen.put(d, true);
                            XposedBridge.log(TAG + ": matched target dialog; dismissing");
                            d.dismiss();
                        }
                    } catch (Throwable t) { XposedBridge.log(TAG + ": scan error=" + t); }
                }
            });
        } catch (Throwable t) { XposedBridge.log(TAG + ": hook error=" + t); }
    }

    private static void scan(View v, StringBuilder b, int depth) {
        if (v == null || depth > 24) return;
        if (v instanceof TextView) {
            CharSequence s = ((TextView) v).getText();
            if (s != null) b.append(s).append('\n');
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i=0; i<g.getChildCount(); i++) scan(g.getChildAt(i), b, depth+1);
        }
    }
}
