package nl.ktools.kdash

import java.io.File
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.kotlinModule
import com.fasterxml.jackson.module.kotlin.readValue

data class KDashConfig(
    val contexts: List<KDContext>
)

data class KDContext(
    val name: String,
    val id: String,
    val namespaces: List<String>
)

fun loadKDashConfig(path: String): KDashConfig =
    ObjectMapper(YAMLFactory())
        .apply { registerModule(kotlinModule()) }
        .readValue(File(path))