/* SPDX-License-Identifier: AGPL-3.0-or-later */
package com.sevtinge.hyperceiler.diagnostics;
import com.sevtinge.hyperceiler.R;
import com.sevtinge.hyperceiler.common.base.BaseActivity;


public class FeedbackActivity extends BaseActivity {
    @Override
    protected int getContentLayoutId() {
        return R.layout.activity_hook_diagnostics;
    }

    @Override
    protected void onCreate() {
        super.onCreate();
        setTitle("问题诊断");
        var manager = getSupportFragmentManager();
        if (manager.findFragmentById(R.id.diagnostics_container) == null) {
            manager.beginTransaction().replace(R.id.diagnostics_container, new FeedbackFragment()).commit();
        }
    }
}
