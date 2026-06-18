package com.siteflow.atlas.core.data.networking.util


fun buildUrl(base: String, path: String): String =
    "${base.trimEnd('/')}/${path.trimStart('/')}"
