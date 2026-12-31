
package com.example.template

import android.app.Activity
import android.content.Intent
import android.net.Uri
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import java.util.regex.Pattern

class MainHook : XposedModule() {

    override fun onPackageReady(param: PackageReadyParam) {
        super.onPackageReady(param)

        if (param.packageName != "com.hul.shikhar.rssm") return

        try {
            val method = Activity::class.java.getDeclaredMethod(
                "startActivity",
                Intent::class.java
            )

            hook(method).intercept { chain ->
                val intent = chain.getArg(0) as? Intent

                if (intent != null &&
                    intent.data?.scheme == "google.navigation"
                ) {
                    val text = intent.data.toString()

                    val pattern = Pattern.compile(
                        "(-?\\d+(?:\\.\\d+)?),\\s*(-?\\d+(?:\\.\\d+)?)"
                    )
                    val matcher = pattern.matcher(text)

                    if (matcher.find()) {
                        val lat = matcher.group(1)
                        val lon = matcher.group(2)

                        intent.action = Intent.ACTION_VIEW
                        intent.data = Uri.parse("geo:$lat,$lon")
                        intent.setClassName(
                            "com.xmap.bluemap",
                            "com.xmap.bluemap.navigation.SharedLocationActivity"
                        )

                        log(
                            android.util.Log.INFO,
                            "BlueMapRedirect",
                            "Redirected to BlueMap: $lat,$lon"
                        )
                    }
                }

                chain.proceed()
            }
        } catch (e: Throwable) {
            log(
                android.util.Log.ERROR,
                "BlueMapRedirect",
                "Hook failed",
                e
            )
        }
    }
}
