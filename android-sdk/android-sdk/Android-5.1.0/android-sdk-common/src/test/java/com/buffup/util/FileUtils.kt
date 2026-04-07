package com.buffup.util

object FileUtils {
    fun readTestResourceFile(fileName: String): String =
        javaClass.classLoader?.getResourceAsStream(fileName)?.bufferedReader()?.readText() ?: ""
}
