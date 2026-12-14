package com.ogbon.protect.sample

import android.app.Application
import com.ogbon.protect.OgbonProtect
import com.ogbon.protect.core.OgbonConfig

class SampleApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        OgbonProtect.init(
            application = this,
            publicKey = DEFAULT_PUBLIC_KEY,
            config = OgbonConfig(
                endpoint = OgbonConfig.DEFAULT_ENDPOINT,
                autoEnforce = true,
                autoTrackLifecycle = true,
                autoLaunchCheck = true,
                fetchRemoteConfig = true,
                debug = true,
            ),
        )
    }

    companion object {
        // Replace with your live key (`ogb_pub_live_...`) from https://my.ogbon.com/agent/keys
        const val DEFAULT_PUBLIC_KEY = "ogb_pub_test_android_sample"
    }
}
