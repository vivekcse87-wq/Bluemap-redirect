
package com.example.template

import android.app.Instrumentation
import android.content.Intent
import android.net.Uri
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.ModuleLoadedParam
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import java.util.regex.Pattern

class MainHook : XposedModule() {

    override fun onModuleLoaded(param: ModuleLoadedParam) {
        super.onModuleLoaded(param)
    }

    override fun onPackageReady(param: PackageReadyParam) {
        super.onPackageReady(param)

        if (param.packageName != "com.hul.shikhar.rssm") return

        try {
            val methods = Instrumentation::class.java.declaredMethods
                .filter {
                    it.name == "execStartActivity" &&
                    it.parameterTypes.any { type ->
                        type == Intent::class.java
                    }
                }

            for (method in methods) {
                hook(method).intercept { chain ->

                    val intent = chain.args.firstOrNull {
                        it is Intent
                    } as? Intent

                    if (intent != null) {
                        val data = intent.data

                        if (data?.scheme == "google.navigation") {
                            val raw = data.toString()
                            val destination = raw.substringAfter("q=", "")

                            val regex = Pattern.compile(
                                "(-?\\d+(?:\\.\\d+)?),\\s*(-?\\d+(?:\\.\\d+)?)"
                            )
                            val matcher = regex.matcher(destination)

                            if (matcher.find()) {
                                val lat = matcher.group(1)
                                val lon = matcher.group(2)

                                val latitude = lat?.toDoubleOrNull()
                                val longitude = lon?.toDoubleOrNull()

                                if (latitude != null && longitude != null &&
                                    latitude in -90.0..90.0 &&
                                    longitude in -180.0..180.0
                                ) {
                                    intent.setAction(Intent.ACTION_VIEW)
                                    intent.setData(
                                        Uri.parse("geo:$latitude,$longitude")
                                    )
                                    intent.setComponent(null)
                                    intent.setPackage("com.xmap.bluemap")
                                }
                            }
                        }
                    }

                    chain.proceed()
                }
            }
        } catch (_: Throwable) {
        }
    }
}
