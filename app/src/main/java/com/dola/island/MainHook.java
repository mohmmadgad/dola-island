package com.dola.island;
import android.util.Log;
import io.github.libxposed.api.XposedModule;
public class MainHook extends XposedModule {
    @Override public void onPackageLoaded(PackageLoadedParam param) {
        if (!"com.android.systemui".equals(param.getPackageName())) return;
        Log.i("DolaIsland", "Loaded in System UI");
    }
}
