package com.wxforwarder.app.core

import org.json.JSONArray
import org.json.JSONObject

object JsonUtils {
    fun toJson(cfg: AppConfig): String {
        val root = JSONObject()
        val maps = JSONArray()
        cfg.mappings.forEach { m ->
            maps.put(JSONObject().apply {
                put("sourceGroup", m.sourceGroup)
                put("targetGroup", m.targetGroup)
                put("enabled", m.enabled)
            })
        }
        root.put("mappings", maps)

        fun bucket(b: BucketCfg) = JSONObject().apply {
            put("capacity", b.capacity)
            put("fill_rate_per_sec", b.fill_rate_per_sec)
            put("warm_start_tokens", b.warm_start_tokens)
        }

        val rl = JSONObject().apply {
            put("mode", cfg.rate_limit.mode)
            put("text_bucket", bucket(cfg.rate_limit.text_bucket))
            put("media_bucket", bucket(cfg.rate_limit.media_bucket))
        }
        root.put("rate_limit", rl)

        val fea = JSONObject().apply {
            put("keyword_filter_enabled", cfg.features.keyword_filter_enabled)
            put("media_forward_enabled", cfg.features.media_forward_enabled)
        }
        root.put("features", fea)
        return root.toString()
    }
}


