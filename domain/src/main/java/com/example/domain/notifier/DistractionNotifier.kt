package com.example.domain.notifier

import com.example.domain.entity.DistractionType

interface DistractionNotifier {
    fun notify(reason: DistractionType)
}