package com.wxforwarder.app.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class ConfigRepository(private val context: Context) {
    suspend fun loadDefault(): AppConfig = withContext(Dispatchers.IO) {
        val json = context.assets.open("default_config.json").bufferedReader().use { it.readText() }
        parse(json)
    }

    fun parse(json: String): AppConfig {
        val root = JSONObject(json)
        val mappings = root.getJSONArray("mappings").let { arr ->
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                GroupMapping(
                    sourceGroup = o.getString("sourceGroup"),
                    targetGroup = o.getString("targetGroup"),
                    enabled = o.optBoolean("enabled", true)
                )
            }
        }

        fun bucket(o: JSONObject) = BucketCfg(
            capacity = o.getDouble("capacity"),
            fill_rate_per_sec = o.getDouble("fill_rate_per_sec"),
            warm_start_tokens = o.getDouble("warm_start_tokens")
        )

        val rl = root.getJSONObject("rate_limit")
        val rate = RateLimitCfg(
            mode = rl.getString("mode"),
            text_bucket = bucket(rl.getJSONObject("text_bucket")),
            media_bucket = bucket(rl.getJSONObject("media_bucket"))
        )

        val fea = root.getJSONObject("features")
        val features = FeatureCfg(
            keyword_filter_enabled = fea.optBoolean("keyword_filter_enabled", false),
            media_forward_enabled = fea.optBoolean("media_forward_enabled", true)
        )

        return AppConfig(mappings, rate, features)
    }
}


