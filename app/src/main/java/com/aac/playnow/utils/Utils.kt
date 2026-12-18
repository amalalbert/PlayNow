package com.aac.playnow.utils

import com.aac.playnow.utils.Constants.GOOGLE_SEARCH_BASE_URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

fun buildGoogleSearchUrl(query: String): String {
    return GOOGLE_SEARCH_BASE_URL +
            URLEncoder.encode(query, StandardCharsets.UTF_8.toString())
}