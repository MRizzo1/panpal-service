package com.panpal.service

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
@EnableAsync
class PanpalServiceApplication

fun main(args: Array<String>) {
    runApplication<PanpalServiceApplication>(*args)
}
