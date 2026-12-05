package com.example.qqtrialdialogblocker;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        TextView v = new TextView(this);
        v.setText("QQTrialDialogBlocker 1.0.0\n\n安装后在 LSPosed 启用模块，作用域仅勾选 QQ (com.tencent.mobileqq)，然后强制停止并重启 QQ。\n\n本模块只尝试匹配‘当前体验活动已经结束’这句提示；不恢复测试资格，也不解除服务端限制。若未命中，请提供 LSPosed 日志供进一步适配。");
        v.setTextSize(16); v.setPadding(32, 40, 32, 40); setContentView(v);
    }
}
