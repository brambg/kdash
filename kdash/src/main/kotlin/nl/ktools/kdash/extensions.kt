package nl.ktools.kdash

import java.time.Duration
import java.time.OffsetDateTime
import io.kubernetes.client.openapi.models.V1Pod

object AnsiColor {
    const val RED = "\u001B[91m"
    const val GREEN = "\u001B[92m"
    const val YELLOW = "\u001B[93m"
    const val BLUE = "\u001B[94m"
    const val RESET = "\u001B[0m"
}

val INIT_STATUSES = setOf(
    "ContainerCreating",
    "Pending",
    "PodInitializing",
)
val OK_STATUSES = setOf(
    "Running",
    "Succeeded",
)
val ERROR_STATUSES = setOf(
    "CrashLoopBackOff",
    "CreateContainerConfigError",
    "ErrImagePull",
    "Error",
    "ImagePullBackOff",
    "OOMKilled",
    "RunContainerError",
    "Terminating",
)

fun V1Pod.name(): String = this.metadata?.name ?: "<unknown>"

fun V1Pod.readyContainers(): String {
    val total = spec?.containers?.size ?: 0
    val ready = status?.containerStatuses?.count { it.ready } ?: 0
    return "$ready/$total"
}

fun V1Pod.restartCount(): Int =
    status?.containerStatuses?.sumOf { it.restartCount } ?: 0

fun V1Pod.age(): String {
    val creationTime = metadata?.creationTimestamp ?: return "<unknown>"
    val duration = Duration.between(creationTime, OffsetDateTime.now())
    return when {
        duration.toDays() > 0 -> "${duration.toDays()}d"
        duration.toHours() > 0 -> "${duration.toHours()}h"
        else -> "${duration.toMinutes()}m"
    }
}

fun V1Pod.podStatus(): String {
    // Mirrors kubectl's status resolution logic
    val phase = status?.phase ?: return "Unknown"

    // Check for deletion (Terminating)
    if (metadata?.deletionTimestamp != null) return "Terminating"

    // Check container states for more specific status
    status?.containerStatuses?.forEach { cs ->
        val waiting = cs.state?.waiting
        val terminated = cs.state?.terminated
        when {
            terminated != null && terminated.exitCode != 0 -> return terminated.reason ?: "Error"
            waiting?.reason != null -> return waiting.reason!!
        }
    }

    // Check init containers
    status?.initContainerStatuses?.forEachIndexed { i, cs ->
        val waiting = cs.state?.waiting
        val terminated = cs.state?.terminated
        when {
            terminated?.exitCode != 0 -> return "Init:${terminated?.reason ?: "Error"}"
            waiting?.reason != null && waiting.reason != "PodInitializing" ->
                return "Init:${waiting.reason}"

            else -> if (!(cs.ready)) return "Init:$i/${spec?.initContainers?.size}"
        }
    }

    return phase
}
