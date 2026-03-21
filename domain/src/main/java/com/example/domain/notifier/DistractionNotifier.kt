package com.example.domain.notifier

interface DistractionNotifier {
    fun notify(reason: Reason)

    enum class Reason {
        NOISE,
        MOVEMENT
    }
}