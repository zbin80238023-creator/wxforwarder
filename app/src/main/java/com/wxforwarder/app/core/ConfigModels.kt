package com.wxforwarder.app.core

data class GroupMapping(
    val sourceGroup: String,
    val targetGroup: String,
    val enabled: Boolean
)

data class BucketCfg(
    val capacity: Double,
    val fill_rate_per_sec: Double,
    val warm_start_tokens: Double
)

data class RateLimitCfg(
    val mode: String,
    val text_bucket: BucketCfg,
    val media_bucket: BucketCfg
)

data class FeatureCfg(
    val keyword_filter_enabled: Boolean,
    val media_forward_enabled: Boolean
)

data class AppConfig(
    val mappings: List<GroupMapping>,
    val rate_limit: RateLimitCfg,
    val features: FeatureCfg
)


