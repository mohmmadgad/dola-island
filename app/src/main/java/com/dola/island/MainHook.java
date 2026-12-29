package com.dola.island;
import android.util.Log;
import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
public class MainHook extends XposedModule {
    public MainHook(XposedInterface base, ModuleLoadedParam param) {
        super(base, param);
    }
    @Override public void onPackageLoaded(PackageLoadedParam param) {
        if (!"com.android.systemui".equals(param.getPackageName())) return;
        Log.i("DolaIsland", "Loaded in System UI");
    }
}
